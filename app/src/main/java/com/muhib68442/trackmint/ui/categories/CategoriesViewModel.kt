package com.muhib68442.trackmint.ui.categories

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muhib68442.trackmint.domain.model.Category
import com.muhib68442.trackmint.domain.model.CategoryType
import com.muhib68442.trackmint.domain.repository.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class CategoriesViewModel @Inject constructor(
    private val repository: CategoryRepository,
) : ViewModel() {

    val categories: StateFlow<List<Category>> = repository.observeAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    fun add(name: String, type: CategoryType, position: Int? = null) = viewModelScope.launch {
        runCatching { repository.add(name, type, position) }
            .onFailure { _messages.send(it.message ?: "Could not add category") }
    }

    fun update(id: Long, name: String, type: CategoryType, position: Int? = null) =
        viewModelScope.launch {
            runCatching { repository.update(id, name, type, position) }
                .onFailure { _messages.send(it.message ?: "Could not update category") }
        }

    fun move(id: Long, offset: Int) = viewModelScope.launch {
        runCatching { repository.move(id, offset) }
            .onFailure { _messages.send(it.message ?: "Could not reorder categories") }
    }

    fun delete(id: Long) = viewModelScope.launch {
        runCatching { repository.delete(id) }
            .onFailure { _messages.send(it.message ?: "Could not delete category") }
    }
}
