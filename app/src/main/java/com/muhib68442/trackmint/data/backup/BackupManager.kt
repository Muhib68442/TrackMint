package com.muhib68442.trackmint.data.backup

import androidx.room.withTransaction
import com.muhib68442.trackmint.BuildConfig
import com.muhib68442.trackmint.core.backup.BackupCategory
import com.muhib68442.trackmint.core.backup.BackupEntry
import com.muhib68442.trackmint.core.backup.BackupFile
import com.muhib68442.trackmint.core.backup.BackupRecord
import com.muhib68442.trackmint.core.backup.CsvExporter
import com.muhib68442.trackmint.core.backup.CsvRow
import com.muhib68442.trackmint.core.backup.ValidationResult
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.time.Dates
import com.muhib68442.trackmint.data.local.DefaultCategories
import com.muhib68442.trackmint.data.local.TrackMintDatabase
import com.muhib68442.trackmint.data.local.dao.CategoryDao
import com.muhib68442.trackmint.data.local.dao.EntryDao
import com.muhib68442.trackmint.data.local.dao.RecordDao
import com.muhib68442.trackmint.data.local.entity.CategoryEntity
import com.muhib68442.trackmint.data.local.entity.EntryEntity
import com.muhib68442.trackmint.data.local.entity.RecordEntity
import com.muhib68442.trackmint.domain.model.EntryType
import com.muhib68442.trackmint.domain.repository.SettingsRepository
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

enum class ImportMode { MERGE, REPLACE }

data class BackupStats(val records: Int, val entries: Int)

data class ImportSummary(
    val recordsAdded: Int,
    val entriesAdded: Int,
    val categoriesAdded: Int,
    val skippedEntries: Int,
    val currency: Currency,
    val currencyChanged: Boolean,
)

/**
 * Reads and writes whole-dataset backups. Exports are transactional snapshots;
 * imports either merge into existing data or replace it atomically.
 */
@Singleton
class BackupManager @Inject constructor(
    private val db: TrackMintDatabase,
    private val recordDao: RecordDao,
    private val entryDao: EntryDao,
    private val categoryDao: CategoryDao,
    private val settingsRepository: SettingsRepository,
) {

    val stats: Flow<BackupStats> = combine(
        recordDao.observeAllCount(),
        entryDao.observeAllCount(),
    ) { records, entries -> BackupStats(records, entries) }

    suspend fun exportDocument(
        now: Long = System.currentTimeMillis(),
    ): BackupFile {
        val settings = settingsRepository.settings.first()
        return db.withTransaction {
            val entriesByRecord = entryDao.getAll().groupBy { it.recordId }
            BackupFile(
                format = BackupFile.FORMAT,
                schemaVersion = BackupFile.SCHEMA_VERSION,
                appVersion = BuildConfig.VERSION_NAME,
                exportedAt = Instant.ofEpochMilli(now).toString(),
                currencyCode = settings.currency.code,
                categories = categoryDao.getAll().map { it.toBackup() },
                records = recordDao.getAll().map { record ->
                    record.toBackup().copy(
                        entries = entriesByRecord[record.id]
                            .orEmpty()
                            .sortedWith(compareBy({ it.sortOrder }, { it.entryDate }, { it.id }))
                            .map { it.toBackup() },
                    )
                },
            )
        }
    }

    suspend fun exportCsv(): String {
        val currency = settingsRepository.settings.first().currency
        val rows = db.withTransaction {
            val categories = categoryDao.getAll().associateBy { it.id }
            val records = recordDao.getAll().associateBy { it.id }
            entryDao.getAll()
                .sortedWith(
                    compareBy(
                        { records[it.recordId]?.name.orEmpty() },
                        { it.sortOrder },
                        { it.entryDate },
                        { it.id },
                    ),
                )
                .mapNotNull { entry ->
                    val record = records[entry.recordId] ?: return@mapNotNull null
                    CsvRow(
                        recordName = record.name,
                        entryName = entry.name,
                        type = entry.type,
                        amountMinor = entry.amountMinor,
                        dateMillis = entry.entryDate,
                        categoryName = entry.categoryId?.let { categories[it]?.name },
                        note = entry.note,
                    )
                }
        }
        return CsvExporter.build(rows, currency, Dates.zone())
    }

    suspend fun importDocument(
        result: ValidationResult,
        mode: ImportMode,
        now: Long = System.currentTimeMillis(),
    ): ImportSummary {
        val document = result.backup
        val previousCurrency = settingsRepository.settings.first().currency

        val added = db.withTransaction {
            if (mode == ImportMode.REPLACE) {
                entryDao.deleteAll()
                recordDao.deleteAll()
                categoryDao.deleteAll()
                categoryDao.insertAll(DefaultCategories.all.map { it.copy(id = 0) })
            }

            val existingCategories = categoryDao.getAll()
            val categoryIds = HashMap<Long, Long>()
            var categoriesAdded = 0
            var nextCategoryOrder = (existingCategories.maxOfOrNull { it.sortOrder } ?: -1) + 1

            document.categories.forEach { category ->
                val match = existingCategories.firstOrNull {
                    it.name.equals(category.name, ignoreCase = true) && it.type == category.type
                }
                if (match != null) {
                    categoryIds[category.id] = match.id
                } else {
                    categoryIds[category.id] = categoryDao.insert(
                        CategoryEntity(
                            name = category.name,
                            type = category.type,
                            colorHex = category.colorHex,
                            iconKey = category.iconKey,
                            isDefault = category.isDefault,
                            sortOrder = nextCategoryOrder++,
                        ),
                    )
                    categoriesAdded++
                }
            }

            val usedNames = recordDao.getAll()
                .mapTo(HashSet()) { it.name.lowercase() }
            var recordsAdded = 0
            var entriesAdded = 0

            document.records.forEach { record ->
                val name = uniqueName(record.name, usedNames)
                usedNames += name.lowercase()
                val recordId = recordDao.insert(
                    RecordEntity(
                        name = name,
                        note = record.note,
                        colorTag = record.colorTag,
                        createdAt = record.createdAt.takeIf { it > 0 } ?: now,
                        updatedAt = now,
                        sortOrder = record.sortOrder,
                        isArchived = record.isArchived,
                    ),
                )
                recordsAdded++

                record.entries.forEach { entry ->
                    entryDao.insert(
                        EntryEntity(
                            recordId = recordId,
                            name = entry.name,
                            type = EntryType.fromValue(entry.type),
                            amountMinor = entry.amountMinor,
                            categoryId = entry.categoryId?.let { categoryIds[it] },
                            entryDate = entry.entryDate,
                            note = entry.note,
                            createdAt = entry.createdAt.takeIf { it > 0 } ?: now,
                            updatedAt = entry.updatedAt.takeIf { it > 0 } ?: now,
                            sortOrder = entry.sortOrder,
                        ),
                    )
                    entriesAdded++
                }
            }

            Triple(recordsAdded, entriesAdded, categoriesAdded)
        }

        val currency = Currency.fromCode(document.currencyCode)
        if (currency != previousCurrency) {
            settingsRepository.setCurrency(currency)
        }

        return ImportSummary(
            recordsAdded = added.first,
            entriesAdded = added.second,
            categoriesAdded = added.third,
            skippedEntries = result.skippedEntries,
            currency = currency,
            currencyChanged = currency != previousCurrency,
        )
    }

    /** Deletes all records, entries and custom categories, then reseeds defaults. */
    suspend fun clearAll() = db.withTransaction {
        entryDao.deleteAll()
        recordDao.deleteAll()
        categoryDao.deleteAll()
        categoryDao.insertAll(DefaultCategories.all.map { it.copy(id = 0) })
    }

    private fun uniqueName(original: String, used: Set<String>): String {
        if (original.lowercase() !in used) return original
        val base = original.take(60).trimEnd()
        var candidate = "$base (imported)"
        var index = 2
        while (candidate.lowercase() in used) {
            candidate = "$base (imported $index)"
            index++
        }
        return candidate.take(80)
    }

    private fun CategoryEntity.toBackup() = BackupCategory(
        id = id,
        name = name,
        type = type,
        colorHex = colorHex,
        iconKey = iconKey,
        isDefault = isDefault,
    )

    private fun RecordEntity.toBackup() = BackupRecord(
        id = id,
        name = name,
        note = note,
        colorTag = colorTag,
        createdAt = createdAt,
        updatedAt = updatedAt,
        sortOrder = sortOrder,
        isArchived = isArchived,
    )

    private fun EntryEntity.toBackup() = BackupEntry(
        id = id,
        name = name,
        type = type.value,
        amountMinor = amountMinor,
        categoryId = categoryId,
        entryDate = entryDate,
        note = note,
        createdAt = createdAt,
        updatedAt = updatedAt,
        sortOrder = sortOrder,
    )
}
