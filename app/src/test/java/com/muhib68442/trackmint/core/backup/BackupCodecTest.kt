package com.muhib68442.trackmint.core.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCodecTest {

    private fun sample() = BackupFile(
        format = BackupFile.FORMAT,
        schemaVersion = BackupFile.SCHEMA_VERSION,
        appVersion = "2.0.0",
        exportedAt = "2026-12-12T10:00:00Z",
        currencyCode = "BDT",
        categories = listOf(
            BackupCategory(id = 1, name = "Food", type = 0, colorHex = "#E67E22", isDefault = true),
        ),
        records = listOf(
            BackupRecord(
                id = 10,
                name = "Tour",
                note = "Summer",
                createdAt = 1_000,
                updatedAt = 2_000,
                entries = listOf(
                    BackupEntry(
                        id = 100,
                        name = "Advance",
                        type = 1,
                        amountMinor = 500_000,
                        entryDate = 1_500,
                        createdAt = 1_500,
                        updatedAt = 1_500,
                    ),
                ),
            ),
        ),
    )

    @Test
    fun roundTripPreservesEverything() {
        val decoded = BackupCodec.decode(BackupCodec.encode(sample()))
        assertEquals(sample(), decoded)
    }

    @Test
    fun ignoresUnknownFields() {
        val text = """
            {
              "format": "trackmint-backup",
              "schemaVersion": 2,
              "appVersion": "2.0.0",
              "exportedAt": "2026-12-12T10:00:00Z",
              "currencyCode": "BDT",
              "categories": [],
              "records": [],
              "unknownField": { "future": true }
            }
        """.trimIndent()

        assertEquals(0, BackupCodec.decode(text).records.size)
    }

    @Test
    fun acceptsLeadingByteOrderMark() {
        val text = "\uFEFF" + BackupCodec.encode(sample())
        assertEquals("Tour", BackupCodec.decode(text).records.single().name)
    }

    @Test
    fun rejectsBlankFile() {
        val error = assertThrows(BackupException::class.java) {
            BackupCodec.decode("   ")
        }
        assertTrue(error.message!!.contains("empty"))
    }

    @Test
    fun rejectsInvalidJson() {
        val error = assertThrows(BackupException::class.java) {
            BackupCodec.decode("{not json")
        }
        assertTrue(error.message!!.contains("isn't a valid"))
    }

    @Test
    fun rejectsNonBackupJson() {
        assertThrows(BackupException::class.java) {
            BackupCodec.decode("""{"hello":"world"}""")
        }
    }

    @Test
    fun rejectsWrongFormat() {
        val text = BackupCodec.encode(sample()).replace("trackmint-backup", "other-app")
        assertThrows(BackupException::class.java) {
            BackupValidator.validate(BackupCodec.decode(text), nowMillis = 1_000_000)
        }
    }
}
