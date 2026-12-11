package com.muhib68442.trackmint.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.domain.model.RecordSummary
import com.muhib68442.trackmint.domain.repository.EntryRepository
import com.muhib68442.trackmint.domain.repository.RecordRepository
import com.muhib68442.trackmint.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DashboardUiState(
    val isLoading: Boolean = true,
    val currency: Currency = Currency.BDT,
    val recordCount: Int = 0,
    val depositMinor: Long = 0,
    val expenseMinor: Long = 0,
    val recentRecords: List<RecordSummary> = emptyList(),
) {
    val remainingMinor: Long get() = depositMinor - expenseMinor
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val recordRepository: RecordRepository,
    entryRepository: EntryRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val state: StateFlow<DashboardUiState> = combine(
        recordRepository.records,
        entryRepository.globalTotals(),
        settingsRepository.settings,
    ) { records, totals, settings ->
        DashboardUiState(
            isLoading = false,
            currency = settings.currency,
            recordCount = records.size,
            depositMinor = totals.depositMinor,
            expenseMinor = totals.expenseMinor,
            recentRecords = records.take(5),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
    )
}
