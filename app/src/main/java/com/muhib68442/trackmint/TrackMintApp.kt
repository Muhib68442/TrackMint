package com.muhib68442.trackmint

import android.app.Application
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TrackMintApp : Application() {

    override fun onCreate() {
        super.onCreate()
        registerShortcuts()
    }

    private fun registerShortcuts() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) return
        val manager = getSystemService(ShortcutManager::class.java) ?: return

        val newRecord = ShortcutInfo.Builder(this, SHORTCUT_NEW_RECORD)
            .setShortLabel(getString(R.string.shortcut_new_record_short))
            .setLongLabel(getString(R.string.shortcut_new_record_long))
            .setIcon(Icon.createWithResource(this, R.drawable.ic_shortcut_new_record))
            .setIntent(
                Intent(this, MainActivity::class.java)
                    .setAction(ACTION_NEW_RECORD),
            )
            .build()

        manager.dynamicShortcuts = listOf(newRecord)
    }

    companion object {
        const val ACTION_NEW_RECORD = "com.muhib68442.trackmint.action.NEW_RECORD"
        const val SHORTCUT_NEW_RECORD = "new_record"
    }
}
