package com.muhib68442.trackmint.ui.undo

import androidx.lifecycle.ViewModel
import com.muhib68442.trackmint.data.undo.UndoManager
import com.muhib68442.trackmint.domain.model.Undoable
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

@HiltViewModel
class UndoViewModel @Inject constructor(
    private val undoManager: UndoManager,
) : ViewModel() {

    val pending: StateFlow<Undoable?> = undoManager.pending

    suspend fun undo(): Boolean = runCatching { undoManager.undo() }.isSuccess

    fun clear() = undoManager.clear()
}
