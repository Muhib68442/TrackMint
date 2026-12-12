package com.muhib68442.trackmint.core.sound

import android.content.Context
import android.media.AudioManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

/**
 * Lightweight tap feedback using the system's built-in click sound. This uses
 * [AudioManager] rather than a bundled audio file, so it stays silent in silent
 * mode and needs no permissions or assets.
 */
object SoundFeedback {

    fun playClick(context: Context) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (audio.ringerMode == AudioManager.RINGER_MODE_SILENT) return
        runCatching { audio.playSoundEffect(AudioManager.FX_KEY_CLICK, CLICK_VOLUME) }
    }

    private const val CLICK_VOLUME = 0.35f
}

/** Whether tap sounds are enabled by the user setting. */
val LocalSoundEnabled = staticCompositionLocalOf { true }

/**
 * Returns a stable callback that plays the system click sound when tap sounds
 * are enabled. Call it inside button/chip click handlers.
 */
@Composable
fun rememberClickSound(): () -> Unit {
    val context = LocalContext.current
    val enabled = LocalSoundEnabled.current
    return remember(context, enabled) {
        {
            if (enabled) SoundFeedback.playClick(context.applicationContext)
        }
    }
}
