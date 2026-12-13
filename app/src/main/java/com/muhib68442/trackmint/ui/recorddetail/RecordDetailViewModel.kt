package com.muhib68442.trackmint.ui.recorddetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.data.undo.UndoManager
import com.muhib68442.trackmint.domain.model.Category
import com.muhib68442.trackmint.domain.model.Entry
import com.muhib68442.trackmint.domain.model.EntryType
import com.muhib68442.trackmint.domain.model.Record
import com.muhib68442.trackmint.domain.model.RecordSnapshot
import com.muhib68442.trackmint.domain.model.RecordTotals
import com.muhib68442.trackmint.domain.model.Undoable
import com.muhib68442.trackmint.domain.repository.CategoryRepository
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
    val categories: List<Category> = emptyList(),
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
    private val categoryRepository: CategoryRepository,
    private val undoManager: UndoManager,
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
        categoryRepository.observeAll(),
    ) { record, entries, totals, settings, categories ->
        RecordDetailUiState(
            isLoading = false,
            record = record,
            entries = entries,
            totals = totals,
            currency = settings.currency,
            categories = categories,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecordDetailUiState(),
    )

    fun addEntry(
        name: String,
        type: EntryType,
        amountInput: String,
        entryDate: Long,
        note: String?,
        categoryId: Long?,
    ) {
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
                    entryDate = entryDate,
                    note = note,
                    categoryId = categoryId,
                )
            }.onFailure {
                _events.send(RecordDetailEvent.Message(it.message ?: "Could not add entry"))
            }
        }
    }

    fun updateEntry(
        id: Long,
        name: String,
        type: EntryType,
        amountInput: String,
        entryDate: Long,
        note: String?,
        categoryId: Long?,
    ) {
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
                    entryDate = entryDate,
                    note = note,
                    categoryId = categoryId,
                )
            }.onFailure {
                _events.send(RecordDetailEvent.Message(it.message ?: "Could not update entry"))
            }
        }
    }

    fun deleteEntry(id: Long) = viewModelScope.launch {
        val entry = state.value.entries.firstOrNull { it.id == id }
        runCatching { entryRepository.delete(id) }
            .onSuccess {
                if (entry != null) undoManager.offer(Undoable.EntryDeleted(entry))
            }
            .onFailure { _events.send(RecordDetailEvent.Message(it.message ?: "Could not delete entry")) }
    }

    fun deleteRecord() = viewModelScope.launch {
        val record = state.value.record
        val entries = state.value.entries
        runCatching { recordRepository.delete(recordId) }
            .onSuccess {
                if (record != null) {
                    undoManager.offer(
                        Undoable.RecordDeleted(RecordSnapshot(record, entries)),
                    )
                }
                _events.send(RecordDetailEvent.RecordDeleted)
            }
            .onFailure { _events.send(RecordDetailEvent.Message(it.message ?: "Could not delete record")) }
    }
}
