package com.muhib68442.trackmint.core.backup

import com.muhib68442.trackmint.core.money.Currency

/** Outcome of checking a decoded backup before it touches the database. */
data class ValidationResult(
    /** Sanitized copy of the file that is safe to import. */
    val backup: BackupFile,
    val warnings: List<String>,
    /** Entries dropped because they were structurally unusable. */
    val skippedEntries: Int,
)

/**
 * Sanitizes and validates an imported backup. Structural problems throw
 * [BackupException]; recoverable problems (bad dates, dangling categories,
 * invalid individual entries) are repaired and collected as warnings so one
 * bad row cannot block the whole restore.
 */
object BackupValidator {

    const val MAX_RECORDS = 100_000
    const val MAX_ENTRIES = 1_000_000

    private const val MAX_RECORD_NAME = 80
    private const val MAX_ENTRY_NAME = 120
    private const val MAX_CATEGORY_NAME = 80
    private const val MAX_WARNINGS = 20
    private const val YEAR_MILLIS = 365L * 24 * 60 * 60 * 1000

    fun validate(raw: BackupFile, nowMillis: Long): ValidationResult {
        requireStructure(raw)

        val warnings = mutableListOf<String>()

        val totalEntries = raw.records.sumOf { it.entries.size }
        if (raw.records.size > MAX_RECORDS || totalEntries > MAX_ENTRIES) {
            throw BackupException("This backup is too large to import.")
        }

        val currency = Currency.entries.firstOrNull {
            it.code.equals(raw.currencyCode.trim(), ignoreCase = true)
        }
        if (currency == null) {
            warnings += "Unknown currency \"${raw.currencyCode.trim()}\". Amounts will use BDT."
        }

        val categories = buildList {
            raw.categories.forEach { category ->
                val name = category.name.trim()
                if (name.isEmpty()) {
                    warnings += "Skipped a category with no name."
                } else {
                    add(
                        category.copy(
                            name = name.take(MAX_CATEGORY_NAME),
                            type = category.type.coerceIn(0, 2),
                            colorHex = category.colorHex?.trim()?.ifBlank { null },
                            iconKey = category.iconKey?.trim()?.ifBlank { null },
                        ),
                    )
                }
            }
        }
        val knownCategoryIds = categories.mapTo(HashSet()) { it.id }

        var skipped = 0
        val latestSaneDate = nowMillis + YEAR_MILLIS

        val records = buildList {
            raw.records.forEach recordLoop@{ record ->
                val name = record.name.trim()
                if (name.isEmpty()) {
                    warnings += "Skipped a record with no name."
                    return@recordLoop
                }

                val entries = buildList {
                    record.entries.forEach entryLoop@{ entry ->
                        val entryName = entry.name.trim()
                        if (entryName.isEmpty() || entry.amountMinor <= 0 || entry.type !in 0..1) {
                            skipped++
                            return@entryLoop
                        }

                        var date = entry.entryDate
                        if (date < 0 || date > latestSaneDate) {
                            date = nowMillis
                            warnings += "\"$entryName\" had an unusual date and was set to today."
                        }

                        var categoryId = entry.categoryId
                        if (categoryId != null && categoryId !in knownCategoryIds) {
                            categoryId = null
                            warnings += "\"$entryName\" referenced a missing category."
                        }

                        add(
                            entry.copy(
                                name = entryName.take(MAX_ENTRY_NAME),
                                entryDate = date,
                                categoryId = categoryId,
                                note = entry.note?.trim()?.ifBlank { null },
                            ),
                        )
                    }
                }

                add(
                    record.copy(
                        name = name.take(MAX_RECORD_NAME),
                        note = record.note?.trim()?.ifBlank { null },
                        createdAt = record.createdAt.takeIf { it > 0 } ?: nowMillis,
                        updatedAt = record.updatedAt.takeIf { it > 0 } ?: nowMillis,
                        sortOrder = record.sortOrder.coerceAtLeast(0),
                        entries = entries,
                    ),
                )
            }
        }

        return ValidationResult(
            backup = raw.copy(
                currencyCode = currency?.code ?: Currency.BDT.code,
                categories = categories,
                records = records,
            ),
            warnings = warnings.distinct().take(MAX_WARNINGS),
            skippedEntries = skipped,
        )
    }

    private fun requireStructure(raw: BackupFile) {
        if (raw.format != BackupFile.FORMAT) {
            throw BackupException("This file isn't a TrackMint backup.")
        }
        if (raw.schemaVersion > BackupFile.SCHEMA_VERSION) {
            throw BackupException("This backup was made by a newer version of TrackMint.")
        }
        if (raw.schemaVersion < BackupFile.SCHEMA_VERSION) {
            throw BackupException("This backup format is no longer supported.")
        }
    }
}
