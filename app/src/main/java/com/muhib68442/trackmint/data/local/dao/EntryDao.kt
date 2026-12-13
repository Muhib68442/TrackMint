package com.muhib68442.trackmint.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.muhib68442.trackmint.data.local.entity.EntryEntity
import com.muhib68442.trackmint.data.local.projection.EntryTotals
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {

    @Query(
        """
        SELECT * FROM entries
        WHERE record_id = :recordId
        ORDER BY sort_order, entry_date, id
        """,
    )
    fun observeForRecord(recordId: Long): Flow<List<EntryEntity>>

    @Query("SELECT * FROM entries WHERE id = :id")
    suspend fun getById(id: Long): EntryEntity?

    @Query("SELECT * FROM entries WHERE record_id = :recordId")
    suspend fun getForRecord(recordId: Long): List<EntryEntity>

    @Query("SELECT COALESCE(MAX(sort_order), -1) FROM entries WHERE record_id = :recordId")
    suspend fun maxSortOrder(recordId: Long): Int

    @Query("SELECT * FROM entries")
    suspend fun getAll(): List<EntryEntity>

    @Query("SELECT COUNT(*) FROM entries")
    fun observeAllCount(): Flow<Int>

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN type = 1 THEN amount_minor ELSE 0 END), 0) AS deposits,
               COALESCE(SUM(CASE WHEN type = 0 THEN amount_minor ELSE 0 END), 0) AS expenses
        FROM entries WHERE record_id = :recordId
        """,
    )
    fun observeTotals(recordId: Long): Flow<EntryTotals>

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN type = 1 THEN amount_minor ELSE 0 END), 0) AS deposits,
               COALESCE(SUM(CASE WHEN type = 0 THEN amount_minor ELSE 0 END), 0) AS expenses
        FROM entries
        """,
    )
    fun observeGlobalTotals(): Flow<EntryTotals>

    @Insert
    suspend fun insert(entry: EntryEntity): Long

    @Insert
    suspend fun insertAll(entries: List<EntryEntity>): List<Long>

    @Update
    suspend fun update(entry: EntryEntity)

    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM entries WHERE record_id = :recordId")
    suspend fun deleteForRecord(recordId: Long)

    @Query("DELETE FROM entries")
    suspend fun deleteAll()
}
