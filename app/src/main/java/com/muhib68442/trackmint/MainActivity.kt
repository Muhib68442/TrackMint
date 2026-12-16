package com.muhib68442.trackmint

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.util.Consumer
import androidx.core.view.WindowCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muhib68442.trackmint.domain.model.ThemeMode
import com.muhib68442.trackmint.ui.navigation.TrackMintRoot
import com.muhib68442.trackmint.ui.settings.SettingsViewModel
import com.muhib68442.trackmint.ui.theme.TrackMintTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settingsViewModel: SettingsViewModel = hiltViewModel()
            val settings by settingsViewModel.settings.collectAsStateWithLifecycle()
            var openNewRecord by remember {
                mutableStateOf(intent?.action == TrackMintApp.ACTION_NEW_RECORD)
            }

            DisposableEffect(Unit) {
                val listener = Consumer<Intent> { newIntent ->
                    if (newIntent.action == TrackMintApp.ACTION_NEW_RECORD) {
                        openNewRecord = true
                    }
                }
                addOnNewIntentListener(listener)
                onDispose { removeOnNewIntentListener(listener) }
            }

            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            TrackMintTheme(
                darkTheme = darkTheme,
                dynamicColor = settings.useDynamicColor,
                fontScale = settings.fontScale,
                soundEnabled = settings.soundEnabled,
            ) {
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !darkTheme
                        isAppearanceLightNavigationBars = !darkTheme
                    }
                }
                TrackMintRoot(
                    startNewRecord = openNewRecord,
                    onNewRecordHandled = { openNewRecord = false },
                )
            }
        }
    }
}
