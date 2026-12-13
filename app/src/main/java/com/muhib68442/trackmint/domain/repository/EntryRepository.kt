package com.muhib68442.trackmint.domain.repository

import com.muhib68442.trackmint.domain.model.Entry
import com.muhib68442.trackmint.domain.model.EntryType
import com.muhib68442.trackmint.domain.model.RecordTotals
import kotlinx.coroutines.flow.Flow

interface EntryRepository {
    fun entries(recordId: Long): Flow<List<Entry>>
    fun totals(recordId: Long): Flow<RecordTotals>
    fun globalTotals(): Flow<RecordTotals>

    suspend fun add(
        recordId: Long,
        name: String,
        type: EntryType,
        amountMinor: Long,
        entryDate: Long,
        note: String? = null,
        categoryId: Long? = null,
    ): Long

    suspend fun update(
        id: Long,
        name: String,
        type: EntryType,
        amountMinor: Long,
        entryDate: Long,
        note: String?,
        categoryId: Long?,
    )

    suspend fun delete(id: Long)

    /** Re-inserts an entry with its original id and metadata after an undo. */
    suspend fun restore(entry: Entry)
}
