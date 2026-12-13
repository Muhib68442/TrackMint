package com.muhib68442.trackmint.data.repository

import androidx.room.withTransaction
import com.muhib68442.trackmint.data.local.TrackMintDatabase
import com.muhib68442.trackmint.data.local.dao.EntryDao
import com.muhib68442.trackmint.data.local.dao.RecordDao
import com.muhib68442.trackmint.data.local.entity.RecordEntity
import com.muhib68442.trackmint.data.mapper.toDomain
import com.muhib68442.trackmint.data.mapper.toEntity
import com.muhib68442.trackmint.domain.model.Record
import com.muhib68442.trackmint.domain.model.RecordSnapshot
import com.muhib68442.trackmint.domain.model.RecordSummary
import com.muhib68442.trackmint.domain.repository.RecordRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecordRepositoryImpl @Inject constructor(
    private val db: TrackMintDatabase,
    private val recordDao: RecordDao,
    private val entryDao: EntryDao,
) : RecordRepository {

    override val records: Flow<List<RecordSummary>> =
        recordDao.observeWithTotals().map { rows -> rows.map { it.toDomain() } }

    override fun record(id: Long): Flow<Record?> =
        recordDao.observeById(id).map { it?.toDomain() }

    override suspend fun create(name: String, note: String?): Long {
        val now = System.currentTimeMillis()
        return recordDao.insert(
            RecordEntity(
                name = requireName(name),
                note = note.normalizedNote(),
                createdAt = now,
                updatedAt = now,
            ),
        )
    }

    override suspend fun update(id: Long, name: String, note: String?) {
        val existing = recordDao.getById(id)
            ?: throw IllegalArgumentException("Record $id does not exist")
        recordDao.update(
            existing.copy(
                name = requireName(name),
                note = note.normalizedNote(),
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun delete(id: Long) {
        recordDao.deleteById(id)
    }

    override suspend fun snapshot(id: Long): RecordSnapshot? = db.withTransaction {
        val record = recordDao.getById(id)?.toDomain() ?: return@withTransaction null
        val entries = entryDao.getForRecord(id).map { it.toDomain() }
        RecordSnapshot(record, entries)
    }

    override suspend fun restore(snapshot: RecordSnapshot) = db.withTransaction {
        recordDao.insert(snapshot.record.toEntity())
        snapshot.entries.forEach { entry -> entryDao.insert(entry.toEntity()) }
    }

    private fun requireName(name: String): String {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Record name cannot be empty" }
        require(trimmed.length <= 80) { "Record name is too long (max 80)" }
        return trimmed
    }

    private fun String?.normalizedNote(): String? = this?.trim()?.ifBlank { null }
}
