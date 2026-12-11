package com.muhib68442.trackmint.data.local.projection

/** Projection row for `RecordDao.observeWithTotals()`. */
data class RecordWithTotals(
    val id: Long,
    val name: String,
    val note: String?,
    val updatedAt: Long,
    val deposits: Long,
    val expenses: Long,
)

/** Projection row for a single record's totals. */
data class EntryTotals(
    val deposits: Long,
    val expenses: Long,
)

/** One month bucket for statistics. */
data class MonthlyBucket(
    val month: String,
    val deposits: Long,
    val expenses: Long,
)

/** Expense total for one category. */
data class CategoryTotal(
    val category: String,
    val total: Long,
)
