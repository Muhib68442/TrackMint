package com.muhib68442.trackmint.data.repository

import com.muhib68442.trackmint.data.local.dao.StatsDao
import com.muhib68442.trackmint.domain.model.CategoryStat
import com.muhib68442.trackmint.domain.model.MonthlyStat
import com.muhib68442.trackmint.domain.repository.StatisticsData
import com.muhib68442.trackmint.domain.repository.StatisticsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatisticsRepositoryImpl @Inject constructor(
    private val statsDao: StatsDao,
) : StatisticsRepository {

    override fun observe(from: Long, to: Long): Flow<StatisticsData> = combine(
        statsDao.observeDeposits(from, to),
        statsDao.observeExpenses(from, to),
        statsDao.observeMonthly(from, to),
        statsDao.observeExpenseByCategory(from, to),
    ) { deposits, expenses, monthly, categories ->
        StatisticsData(
            depositsMinor = deposits,
            expensesMinor = expenses,
            monthly = monthly.map {
                MonthlyStat(
                    month = it.month,
                    depositsMinor = it.deposits,
                    expensesMinor = it.expenses,
                )
            },
            categories = categories.map {
                CategoryStat(name = it.category, amountMinor = it.total)
            },
        )
    }
}
