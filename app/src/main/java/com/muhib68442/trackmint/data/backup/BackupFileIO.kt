package com.muhib68442.trackmint.data.backup

import android.content.Context
import android.net.Uri
import com.muhib68442.trackmint.core.backup.BackupException
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Streams backup text to and from a SAF URI without any storage permission. */
@Singleton
class BackupFileIO @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    suspend fun read(uri: Uri): String = withContext(Dispatchers.IO) {
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw BackupException("Could not open the selected file.")
        stream.use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(64 * 1024)
            var total = 0L
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (total > MAX_BYTES) {
                    throw BackupException("This file is too large to import.")
                }
                output.write(buffer, 0, read)
            }
            output.toString(Charsets.UTF_8.name())
        }
    }

    suspend fun write(uri: Uri, text: String, withBom: Boolean = false) = withContext(Dispatchers.IO) {
        val bytes = (if (withBom) "\uFEFF$text" else text).toByteArray(Charsets.UTF_8)
        val stream = context.contentResolver.openOutputStream(uri, "wt")
            ?: throw BackupException("Could not write to the selected file.")
        stream.use { it.write(bytes) }
    }

    /** Best-effort display name for confirmation messages. */
    suspend fun displayName(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull()
    }

    private companion object {
        const val MAX_BYTES = 25L * 1024 * 1024
    }
}
