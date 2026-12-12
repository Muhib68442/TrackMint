package com.muhib68442.trackmint.domain.model

/** Preset time ranges offered on the Statistics screen. */
enum class StatsRange(val label: String) {
    THIS_MONTH("This month"),
    LAST_MONTH("Last month"),
    LAST_3_MONTHS("Last 3 months"),
    LAST_6_MONTHS("Last 6 months"),
    THIS_YEAR("This year"),
    ALL_TIME("All time"),
}

/** One month of aggregated flow. [month] is `YYYY-MM` in local time. */
data class MonthlyStat(
    val month: String,
    val depositsMinor: Long,
    val expensesMinor: Long,
)

/** Expense total for one category; [name] is "Uncategorized" when unset. */
data class CategoryStat(
    val name: String,
    val amountMinor: Long,
)
