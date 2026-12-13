package com.muhib68442.trackmint.data.undo

import com.muhib68442.trackmint.domain.model.Undoable
import com.muhib68442.trackmint.domain.repository.EntryRepository
import com.muhib68442.trackmint.domain.repository.RecordRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds the most recent deletion so any screen can offer a single undo action.
 * Purely in-memory: after the snackbar expires (or the process dies) the
 * deletion is final.
 */
@Singleton
class UndoManager @Inject constructor(
    private val entryRepository: EntryRepository,
    private val recordRepository: RecordRepository,
) {

    private val _pending = MutableStateFlow<Undoable?>(null)
    val pending: StateFlow<Undoable?> = _pending.asStateFlow()

    fun offer(item: Undoable) {
        _pending.value = item
    }

    fun clear() {
        _pending.value = null
    }

    suspend fun undo() {
        val item = _pending.value ?: return
        when (item) {
            is Undoable.EntryDeleted -> entryRepository.restore(item.entry)
            is Undoable.RecordDeleted -> recordRepository.restore(item.snapshot)
        }
        _pending.value = null
    }
}
