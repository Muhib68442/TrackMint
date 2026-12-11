package com.muhib68442.trackmint.ui.recorddetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.core.time.Dates
import com.muhib68442.trackmint.domain.model.Entry
import com.muhib68442.trackmint.domain.model.EntryType
import com.muhib68442.trackmint.domain.model.Record
import com.muhib68442.trackmint.domain.model.RecordTotals
import com.muhib68442.trackmint.domain.repository.EntryRepository
import com.muhib68442.trackmint.domain.repository.RecordRepository
import com.muhib68442.trackmint.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecordDetailUiState(
    val isLoading: Boolean = true,
    val record: Record? = null,
    val entries: List<Entry> = emptyList(),
    val totals: RecordTotals = RecordTotals(0, 0),
    val currency: Currency = Currency.BDT,
) {
    val remainingMinor: Long get() = totals.remainingMinor
}

sealed interface RecordDetailEvent {
    data class Message(val text: String) : RecordDetailEvent
    data object RecordDeleted : RecordDetailEvent
}

@HiltViewModel
class RecordDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val recordRepository: RecordRepository,
    private val entryRepository: EntryRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val recordId: Long = savedStateHandle.get<Long>("recordId") ?: 0L

    private val _events = Channel<RecordDetailEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val state: StateFlow<RecordDetailUiState> = combine(
        recordRepository.record(recordId),
        entryRepository.entries(recordId),
        entryRepository.totals(recordId),
        settingsRepository.settings,
    ) { record, entries, totals, settings ->
        RecordDetailUiState(
            isLoading = false,
            record = record,
            entries = entries,
            totals = totals,
            currency = settings.currency,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecordDetailUiState(),
    )

    fun addEntry(name: String, type: EntryType, amountInput: String) {
        val currency = state.value.currency
        val amount = Money.parse(amountInput, currency)
        if (amount == null || amount <= 0) {
            viewModelScope.launch { _events.send(RecordDetailEvent.Message("Enter a valid amount")) }
            return
        }
        viewModelScope.launch {
            runCatching {
                entryRepository.add(
                    recordId = recordId,
                    name = name,
                    type = type,
                    amountMinor = amount,
                    entryDate = Dates.todayNoonMillis(),
                )
            }.onFailure {
                _events.send(RecordDetailEvent.Message(it.message ?: "Could not add entry"))
            }
        }
    }

    fun updateEntry(id: Long, name: String, type: EntryType, amountInput: String) {
        val currency = state.value.currency
        val amount = Money.parse(amountInput, currency)
        if (amount == null || amount <= 0) {
            viewModelScope.launch { _events.send(RecordDetailEvent.Message("Enter a valid amount")) }
            return
        }
        val existing = state.value.entries.firstOrNull { it.id == id }
        if (existing == null) {
            viewModelScope.launch { _events.send(RecordDetailEvent.Message("Entry not found")) }
            return
        }
        viewModelScope.launch {
            runCatching {
                entryRepository.update(
                    id = id,
                    name = name,
                    type = type,
                    amountMinor = amount,
                    entryDate = existing.entryDate,
                    note = existing.note,
                    categoryId = existing.categoryId,
                )
            }.onFailure {
                _events.send(RecordDetailEvent.Message(it.message ?: "Could not update entry"))
            }
        }
    }

    fun deleteEntry(id: Long) = viewModelScope.launch {
        runCatching { entryRepository.delete(id) }
            .onFailure { _events.send(RecordDetailEvent.Message(it.message ?: "Could not delete entry")) }
    }

    fun deleteRecord() = viewModelScope.launch {
        runCatching { recordRepository.delete(recordId) }
            .onSuccess { _events.send(RecordDetailEvent.RecordDeleted) }
            .onFailure { _events.send(RecordDetailEvent.Message(it.message ?: "Could not delete record")) }
    }
}
