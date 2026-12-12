package com.muhib68442.trackmint.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.muhib68442.trackmint.data.local.entity.RecordEntity
import com.muhib68442.trackmint.data.local.projection.RecordWithTotals
import kotlinx.coroutines.flow.Flow

@Dao
interface RecordDao {

    @Query("SELECT * FROM records WHERE is_archived = 0 ORDER BY updated_at DESC")
    fun observeActive(): Flow<List<RecordEntity>>

    @Query("SELECT * FROM records WHERE id = :id")
    fun observeById(id: Long): Flow<RecordEntity?>

    @Query("SELECT * FROM records WHERE id = :id")
    suspend fun getById(id: Long): RecordEntity?

    @Query("SELECT * FROM records ORDER BY sort_order, id")
    suspend fun getAll(): List<RecordEntity>

    @Query("SELECT COUNT(*) FROM records")
    fun observeAllCount(): Flow<Int>

    @Query(
        """
        SELECT r.id AS id,
               r.name AS name,
               r.note AS note,
               r.updated_at AS updatedAt,
               COALESCE(SUM(CASE WHEN e.type = 1 THEN e.amount_minor ELSE 0 END), 0) AS deposits,
               COALESCE(SUM(CASE WHEN e.type = 0 THEN e.amount_minor ELSE 0 END), 0) AS expenses
        FROM records r
        LEFT JOIN entries e ON e.record_id = r.id
        WHERE r.is_archived = 0
        GROUP BY r.id
        ORDER BY r.updated_at DESC
        """,
    )
    fun observeWithTotals(): Flow<List<RecordWithTotals>>

    @Query(
        """
        SELECT r.id AS id,
               r.name AS name,
               r.note AS note,
               r.updated_at AS updatedAt,
               COALESCE(SUM(CASE WHEN e.type = 1 THEN e.amount_minor ELSE 0 END), 0) AS deposits,
               COALESCE(SUM(CASE WHEN e.type = 0 THEN e.amount_minor ELSE 0 END), 0) AS expenses
        FROM records r
        LEFT JOIN entries e ON e.record_id = r.id
        WHERE r.id = :id
        GROUP BY r.id
        """,
    )
    fun observeWithTotalsById(id: Long): Flow<RecordWithTotals?>

    @Query("SELECT COUNT(*) FROM records WHERE is_archived = 0")
    fun observeCount(): Flow<Int>

    @Insert
    suspend fun insert(record: RecordEntity): Long

    @Update
    suspend fun update(record: RecordEntity)

    @Delete
    suspend fun delete(record: RecordEntity)

    @Query("DELETE FROM records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("UPDATE records SET name = :name, updated_at = :updatedAt WHERE id = :id")
    suspend fun rename(id: Long, name: String, updatedAt: Long)

    @Query("UPDATE records SET updated_at = :updatedAt WHERE id = :id")
    suspend fun touch(id: Long, updatedAt: Long)

    @Query("DELETE FROM records")
    suspend fun deleteAll()
}
