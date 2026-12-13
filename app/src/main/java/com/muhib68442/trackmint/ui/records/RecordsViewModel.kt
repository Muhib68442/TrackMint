package com.muhib68442.trackmint.ui.records

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.data.undo.UndoManager
import com.muhib68442.trackmint.domain.model.RecordSummary
import com.muhib68442.trackmint.domain.model.Undoable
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

data class RecordsUiState(
    val isLoading: Boolean = true,
    val records: List<RecordSummary> = emptyList(),
    val currency: Currency = Currency.BDT,
)

sealed interface RecordsEvent {
    data class Message(val text: String) : RecordsEvent
    data object RecordCreated : RecordsEvent
}

@HiltViewModel
class RecordsViewModel @Inject constructor(
    private val recordRepository: RecordRepository,
    private val undoManager: UndoManager,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _events = Channel<RecordsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    val state: StateFlow<RecordsUiState> = combine(
        recordRepository.records,
        settingsRepository.settings,
    ) { records, settings ->
        RecordsUiState(
            isLoading = false,
            records = records,
            currency = settings.currency,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecordsUiState(),
    )

    fun create(name: String, note: String?) = viewModelScope.launch {
        runCatching { recordRepository.create(name, note) }
            .onSuccess { _events.send(RecordsEvent.RecordCreated) }
            .onFailure { _events.send(RecordsEvent.Message(it.message ?: "Could not create record")) }
    }

    fun rename(id: Long, name: String, note: String?) = viewModelScope.launch {
        runCatching { recordRepository.update(id, name, note) }
            .onSuccess { _events.send(RecordsEvent.Message("Record renamed")) }
            .onFailure { _events.send(RecordsEvent.Message(it.message ?: "Could not rename record")) }
    }

    fun delete(id: Long) = viewModelScope.launch {
        val snapshot = recordRepository.snapshot(id)
        runCatching { recordRepository.delete(id) }
            .onSuccess {
                if (snapshot != null) {
                    undoManager.offer(Undoable.RecordDeleted(snapshot))
                }
            }
            .onFailure { _events.send(RecordsEvent.Message(it.message ?: "Could not delete record")) }
    }
}
