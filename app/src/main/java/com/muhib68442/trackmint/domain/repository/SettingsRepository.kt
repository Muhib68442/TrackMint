package com.muhib68442.trackmint.domain.repository

import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.domain.model.AppSettings
import com.muhib68442.trackmint.domain.model.EntryType
import com.muhib68442.trackmint.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun setCurrency(currency: Currency)
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setAccentTheme(accent: String)
    suspend fun setDynamicColor(enabled: Boolean)
    suspend fun setFontScale(scale: Float)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setFirstRunCompleted(completed: Boolean)
    suspend fun setDefaultEntryType(type: EntryType)
}
