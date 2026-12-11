package com.muhib68442.trackmint.domain.repository

import com.muhib68442.trackmint.domain.model.Record
import com.muhib68442.trackmint.domain.model.RecordSummary
import kotlinx.coroutines.flow.Flow

interface RecordRepository {
    val records: Flow<List<RecordSummary>>
    fun record(id: Long): Flow<Record?>

    suspend fun create(name: String, note: String? = null): Long
    suspend fun update(id: Long, name: String, note: String?)
    suspend fun delete(id: Long)
}
