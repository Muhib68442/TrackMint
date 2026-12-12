package com.muhib68442.trackmint.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.time.StatsRanges
import com.muhib68442.trackmint.domain.model.CategoryStat
import com.muhib68442.trackmint.domain.model.MonthlyStat
import com.muhib68442.trackmint.domain.model.StatsRange
import com.muhib68442.trackmint.domain.repository.SettingsRepository
import com.muhib68442.trackmint.domain.repository.StatisticsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class StatisticsUiState(
    val isLoading: Boolean = true,
    val range: StatsRange = StatsRange.THIS_MONTH,
    val currency: Currency = Currency.BDT,
    val depositsMinor: Long = 0,
    val expensesMinor: Long = 0,
    val monthly: List<MonthlyStat> = emptyList(),
    val categories: List<CategoryStat> = emptyList(),
) {
    val netMinor: Long get() = depositsMinor - expensesMinor

    /** Net as a percentage of deposits; null when there are no deposits. */
    val savingsRatePercent: Double?
        get() = if (depositsMinor > 0) netMinor * 100.0 / depositsMinor else null

    val hasData: Boolean
        get() = depositsMinor != 0L || expensesMinor != 0L || monthly.isNotEmpty()
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val statisticsRepository: StatisticsRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val selectedRange = MutableStateFlow(StatsRange.THIS_MONTH)

    val state: StateFlow<StatisticsUiState> = combine(
        selectedRange,
        settingsRepository.settings,
    ) { range, settings -> range to settings.currency }
        .flatMapLatest { (range, currency) ->
            val bounds = StatsRanges.bounds(range)
            statisticsRepository.observe(bounds.first, bounds.last)
                .map { data ->
                    StatisticsUiState(
                        isLoading = false,
                        range = range,
                        currency = currency,
                        depositsMinor = data.depositsMinor,
                        expensesMinor = data.expensesMinor,
                        monthly = data.monthly,
                        categories = data.categories,
                    )
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatisticsUiState(),
        )

    fun selectRange(range: StatsRange) {
        selectedRange.value = range
    }
}
