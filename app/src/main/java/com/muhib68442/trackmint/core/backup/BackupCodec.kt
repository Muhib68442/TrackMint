package com.muhib68442.trackmint.core.backup

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** JSON encoding/decoding for [BackupFile] with friendly failure messages. */
object BackupCodec {

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        explicitNulls = false
        ignoreUnknownKeys = true
    }

    fun encode(file: BackupFile): String = json.encodeToString(BackupFile.serializer(), file)

    fun decode(text: String): BackupFile {
        val body = text.trimStart('\uFEFF')
        if (body.isBlank()) throw BackupException("This file is empty.")
        return try {
            json.decodeFromString(BackupFile.serializer(), body)
        } catch (_: SerializationException) {
            throw BackupException("This file isn't a valid TrackMint backup.")
        } catch (_: IllegalArgumentException) {
            throw BackupException("This file isn't a valid TrackMint backup.")
        }
    }
}
