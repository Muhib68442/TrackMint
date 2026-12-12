package com.muhib68442.trackmint.core.backup

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Deterministic file names for exported backups. */
object BackupNames {

    private val timestamp = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss")
    private val month = DateTimeFormatter.ofPattern("yyyy-MM")

    fun json(
        instant: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): String = "trackmint_backup_${timestamp.withZone(zone).format(instant)}.json"

    fun csv(
        instant: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): String = "trackmint_entries_${month.withZone(zone).format(instant)}.csv"
}
