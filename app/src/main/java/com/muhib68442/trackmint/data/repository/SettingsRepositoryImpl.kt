package com.muhib68442.trackmint.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.domain.model.AppSettings
import com.muhib68442.trackmint.domain.model.EntryType
import com.muhib68442.trackmint.domain.model.ThemeMode
import com.muhib68442.trackmint.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    private object Keys {
        val currency = stringPreferencesKey("currency_code")
        val themeMode = stringPreferencesKey("theme_mode")
        val accentTheme = stringPreferencesKey("accent_theme")
        val dynamicColor = booleanPreferencesKey("use_dynamic_color")
        val fontScale = floatPreferencesKey("font_scale")
        val soundEnabled = booleanPreferencesKey("sound_enabled")
        val firstRun = booleanPreferencesKey("first_run_completed")
        val defaultEntryType = stringPreferencesKey("default_entry_type")
        val dateFormat = stringPreferencesKey("date_format")
    }

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { prefs ->
            val defaults = AppSettings.Default
            AppSettings(
                currency = Currency.fromCode(prefs[Keys.currency]),
                themeMode = prefs[Keys.themeMode]
                    ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                    ?: defaults.themeMode,
                accentTheme = prefs[Keys.accentTheme] ?: defaults.accentTheme,
                useDynamicColor = prefs[Keys.dynamicColor] ?: defaults.useDynamicColor,
                fontScale = (prefs[Keys.fontScale] ?: defaults.fontScale)
                    .coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE),
                soundEnabled = prefs[Keys.soundEnabled] ?: defaults.soundEnabled,
                firstRunCompleted = prefs[Keys.firstRun] ?: defaults.firstRunCompleted,
                defaultEntryType = prefs[Keys.defaultEntryType]
                    ?.let { runCatching { EntryType.valueOf(it) }.getOrNull() }
                    ?: defaults.defaultEntryType,
                dateFormat = prefs[Keys.dateFormat] ?: defaults.dateFormat,
            )
        }

    override suspend fun setCurrency(currency: Currency) {
        dataStore.edit { it[Keys.currency] = currency.code }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.themeMode] = mode.name }
    }

    override suspend fun setAccentTheme(accent: String) {
        dataStore.edit { it[Keys.accentTheme] = accent }
    }

    override suspend fun setDynamicColor(enabled: Boolean) {
        dataStore.edit { it[Keys.dynamicColor] = enabled }
    }

    override suspend fun setFontScale(scale: Float) {
        dataStore.edit { it[Keys.fontScale] = scale.coerceIn(MIN_FONT_SCALE, MAX_FONT_SCALE) }
    }

    override suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.soundEnabled] = enabled }
    }

    override suspend fun setFirstRunCompleted(completed: Boolean) {
        dataStore.edit { it[Keys.firstRun] = completed }
    }

    override suspend fun setDefaultEntryType(type: EntryType) {
        dataStore.edit { it[Keys.defaultEntryType] = type.name }
    }

    companion object {
        const val MIN_FONT_SCALE = 0.85f
        const val MAX_FONT_SCALE = 1.30f
    }
}
