package com.muhib68442.trackmint.domain.model

import com.muhib68442.trackmint.core.money.Currency

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** User preferences, stored in Preferences DataStore. */
data class AppSettings(
    val currency: Currency = Currency.BDT,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentTheme: String = "mint",
    val useDynamicColor: Boolean = false,
    val fontScale: Float = 1f,
    val soundEnabled: Boolean = true,
    val firstRunCompleted: Boolean = false,
    val defaultEntryType: EntryType = EntryType.EXPENSE,
    val dateFormat: String = "device",
) {
    companion object {
        val Default = AppSettings()
    }
}
