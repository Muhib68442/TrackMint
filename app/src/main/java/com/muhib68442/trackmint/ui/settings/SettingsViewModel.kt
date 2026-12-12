package com.muhib68442.trackmint.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.domain.model.AppSettings
import com.muhib68442.trackmint.domain.model.EntryType
import com.muhib68442.trackmint.domain.model.ThemeMode
import com.muhib68442.trackmint.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppSettings.Default,
    )

    fun setCurrency(currency: Currency) = viewModelScope.launch {
        repository.setCurrency(currency)
    }

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch {
        repository.setThemeMode(mode)
    }

    fun setDynamicColor(enabled: Boolean) = viewModelScope.launch {
        repository.setDynamicColor(enabled)
    }

    fun setFontScale(scale: Float) = viewModelScope.launch {
        repository.setFontScale(scale)
    }

    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch {
        repository.setSoundEnabled(enabled)
    }

    fun setDefaultEntryType(type: EntryType) = viewModelScope.launch {
        repository.setDefaultEntryType(type)
    }

    fun setFirstRunCompleted(completed: Boolean) = viewModelScope.launch {
        repository.setFirstRunCompleted(completed)
    }
}
