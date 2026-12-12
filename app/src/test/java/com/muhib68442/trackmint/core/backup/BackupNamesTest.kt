package com.muhib68442.trackmint.core.backup

import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class BackupNamesTest {

    private val instant = Instant.parse("2026-12-12T10:05:09Z")
    private val zone = ZoneId.of("UTC")

    @Test
    fun jsonUsesSecondPrecision() {
        assertEquals(
            "trackmint_backup_2026-12-12_10-05-09.json",
            BackupNames.json(instant, zone),
        )
    }

    @Test
    fun csvUsesMonthBucket() {
        assertEquals(
            "trackmint_entries_2026-12.csv",
            BackupNames.csv(instant, zone),
        )
    }
}
