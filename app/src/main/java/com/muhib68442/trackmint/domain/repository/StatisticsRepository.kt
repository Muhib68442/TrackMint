package com.muhib68442.trackmint.domain.repository

import com.muhib68442.trackmint.domain.model.CategoryStat
import com.muhib68442.trackmint.domain.model.MonthlyStat
import kotlinx.coroutines.flow.Flow

/** Aggregated data for one time range. All amounts are minor units. */
data class StatisticsData(
    val depositsMinor: Long,
    val expensesMinor: Long,
    val monthly: List<MonthlyStat>,
    val categories: List<CategoryStat>,
) {
    val netMinor: Long get() = depositsMinor - expensesMinor
    val hasData: Boolean get() = monthly.isNotEmpty()
}

interface StatisticsRepository {
    fun observe(from: Long, to: Long): Flow<StatisticsData>
}
