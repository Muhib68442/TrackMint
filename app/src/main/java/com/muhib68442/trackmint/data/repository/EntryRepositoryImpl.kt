package com.muhib68442.trackmint.data.repository

import androidx.room.withTransaction
import com.muhib68442.trackmint.core.entry.EntryRules
import com.muhib68442.trackmint.data.local.TrackMintDatabase
import com.muhib68442.trackmint.data.local.dao.EntryDao
import com.muhib68442.trackmint.data.local.dao.RecordDao
import com.muhib68442.trackmint.data.local.entity.EntryEntity
import com.muhib68442.trackmint.data.mapper.toDomain
import com.muhib68442.trackmint.data.mapper.toEntity
import com.muhib68442.trackmint.domain.model.Entry
import com.muhib68442.trackmint.domain.model.EntryType
import com.muhib68442.trackmint.domain.model.RecordTotals
import com.muhib68442.trackmint.domain.repository.EntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EntryRepositoryImpl @Inject constructor(
    private val db: TrackMintDatabase,
    private val entryDao: EntryDao,
    private val recordDao: RecordDao,
) : EntryRepository {

    override fun entries(recordId: Long): Flow<List<Entry>> =
        entryDao.observeForRecord(recordId).map { rows -> rows.map { it.toDomain() } }

    override fun totals(recordId: Long): Flow<RecordTotals> =
        entryDao.observeTotals(recordId).map { it.toDomain() }

    override fun globalTotals(): Flow<RecordTotals> =
        entryDao.observeGlobalTotals().map { it.toDomain() }

    override suspend fun add(
        recordId: Long,
        name: String,
        type: EntryType,
        amountMinor: Long,
        entryDate: Long,
        note: String?,
        categoryId: Long?,
    ): Long = db.withTransaction {
        val now = System.currentTimeMillis()
        val id = entryDao.insert(
            EntryEntity(
                recordId = recordId,
                name = requireEntryName(name),
                type = type,
                amountMinor = requireAmount(amountMinor),
                categoryId = categoryId,
                entryDate = entryDate,
                note = EntryRules.normalizeNote(note),
                createdAt = now,
                updatedAt = now,
                sortOrder = entryDao.maxSortOrder(recordId) + 1,
            ),
        )
        recordDao.touch(recordId, now)
        id
    }

    override suspend fun update(
        id: Long,
        name: String,
        type: EntryType,
        amountMinor: Long,
        entryDate: Long,
        note: String?,
        categoryId: Long?,
    ) = db.withTransaction {
        val existing = entryDao.getById(id)
            ?: throw IllegalArgumentException("Entry $id does not exist")
        val now = System.currentTimeMillis()
        entryDao.update(
            existing.copy(
                name = requireEntryName(name),
                type = type,
                amountMinor = requireAmount(amountMinor),
                entryDate = entryDate,
                note = EntryRules.normalizeNote(note),
                categoryId = categoryId,
                updatedAt = now,
            ),
        )
        recordDao.touch(existing.recordId, now)
    }

    override suspend fun delete(id: Long) {
        db.withTransaction {
            val existing = entryDao.getById(id) ?: return@withTransaction
            entryDao.deleteById(id)
            recordDao.touch(existing.recordId, System.currentTimeMillis())
        }
    }

    override suspend fun restore(entry: Entry) {
        db.withTransaction {
            entryDao.insert(entry.toEntity())
            recordDao.touch(entry.recordId, System.currentTimeMillis())
        }
    }

    private fun requireEntryName(name: String): String {
        EntryRules.validateName(name)?.let { throw IllegalArgumentException(it) }
        return EntryRules.normalizeName(name)
    }

    private fun requireAmount(amountMinor: Long): Long {
        require(amountMinor > 0) { "Amount must be greater than zero" }
        return amountMinor
    }
}
