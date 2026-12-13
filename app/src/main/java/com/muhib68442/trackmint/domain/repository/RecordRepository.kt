package com.muhib68442.trackmint.domain.repository

import com.muhib68442.trackmint.domain.model.Entry
import com.muhib68442.trackmint.domain.model.Record
import com.muhib68442.trackmint.domain.model.RecordSnapshot
import com.muhib68442.trackmint.domain.model.RecordSummary
import kotlinx.coroutines.flow.Flow

interface RecordRepository {
    val records: Flow<List<RecordSummary>>
    fun record(id: Long): Flow<Record?>

    suspend fun create(name: String, note: String? = null): Long
    suspend fun update(id: Long, name: String, note: String?)
    suspend fun delete(id: Long)

    /** Captures a record and its entries before deletion, for undo. */
    suspend fun snapshot(id: Long): RecordSnapshot?

    /** Restores a snapshot with its original ids, timestamps and ordering. */
    suspend fun restore(snapshot: RecordSnapshot)
}
