package com.muhib68442.trackmint.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.muhib68442.trackmint.data.local.projection.CategoryTotal
import com.muhib68442.trackmint.data.local.projection.MonthlyBucket
import kotlinx.coroutines.flow.Flow

@Dao
interface StatsDao {

    @Query(
        "SELECT COALESCE(SUM(amount_minor), 0) FROM entries " +
            "WHERE type = 1 AND entry_date BETWEEN :from AND :to",
    )
    fun observeDeposits(from: Long, to: Long): Flow<Long>

    @Query(
        "SELECT COALESCE(SUM(amount_minor), 0) FROM entries " +
            "WHERE type = 0 AND entry_date BETWEEN :from AND :to",
    )
    fun observeExpenses(from: Long, to: Long): Flow<Long>

    @Query(
        """
        SELECT strftime('%Y-%m', entry_date / 1000, 'unixepoch', 'localtime') AS month,
               COALESCE(SUM(CASE WHEN type = 1 THEN amount_minor ELSE 0 END), 0) AS deposits,
               COALESCE(SUM(CASE WHEN type = 0 THEN amount_minor ELSE 0 END), 0) AS expenses
        FROM entries
        WHERE entry_date BETWEEN :from AND :to
        GROUP BY month
        ORDER BY month
        """,
    )
    fun observeMonthly(from: Long, to: Long): Flow<List<MonthlyBucket>>

    @Query(
        """
        SELECT COALESCE(c.name, 'Uncategorized') AS category,
               COALESCE(SUM(e.amount_minor), 0) AS total
        FROM entries e
        LEFT JOIN categories c ON c.id = e.category_id
        WHERE e.type = 0 AND e.entry_date BETWEEN :from AND :to
        GROUP BY e.category_id
        ORDER BY total DESC
        """,
    )
    fun observeExpenseByCategory(from: Long, to: Long): Flow<List<CategoryTotal>>
}
