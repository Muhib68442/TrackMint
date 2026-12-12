package com.muhib68442.trackmint.core.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupValidatorTest {

    private val now = 1_766_000_000_000L

    private fun file(
        currency: String = "BDT",
        categories: List<BackupCategory> = emptyList(),
        records: List<BackupRecord> = emptyList(),
    ) = BackupFile(
        format = BackupFile.FORMAT,
        schemaVersion = BackupFile.SCHEMA_VERSION,
        appVersion = "2.0.0",
        exportedAt = "2026-12-12T10:00:00Z",
        currencyCode = currency,
        categories = categories,
        records = records,
    )

    private fun record(
        id: Long = 1,
        name: String = "Tour",
        entries: List<BackupEntry> = emptyList(),
    ) = BackupRecord(
        id = id,
        name = name,
        createdAt = now,
        updatedAt = now,
        entries = entries,
    )

    private fun entry(
        id: Long = 1,
        name: String = "Bus",
        type: Int = 0,
        amountMinor: Long = 1_500,
        entryDate: Long = now,
        categoryId: Long? = null,
    ) = BackupEntry(
        id = id,
        name = name,
        type = type,
        amountMinor = amountMinor,
        entryDate = entryDate,
        categoryId = categoryId,
        createdAt = now,
        updatedAt = now,
    )

    @Test
    fun validBackupPassesWithoutWarnings() {
        val result = BackupValidator.validate(file(records = listOf(record(entries = listOf(entry())))), now)
        assertEquals(1, result.backup.records.size)
        assertEquals(1, result.backup.records.single().entries.size)
        assertTrue(result.warnings.isEmpty())
        assertEquals(0, result.skippedEntries)
    }

    @Test
    fun newerSchemaIsRejected() {
        val raw = file().copy(schemaVersion = 3)
        val error = assertThrows(BackupException::class.java) {
            BackupValidator.validate(raw, now)
        }
        assertTrue(error.message!!.contains("newer"))
    }

    @Test
    fun olderSchemaIsRejected() {
        val raw = file().copy(schemaVersion = 1)
        assertThrows(BackupException::class.java) {
            BackupValidator.validate(raw, now)
        }
    }

    @Test
    fun blankRecordNameIsSkipped() {
        val result = BackupValidator.validate(
            file(records = listOf(record(name = "   "), record(id = 2, name = "Valid"))),
            now,
        )
        assertEquals(1, result.backup.records.size)
        assertEquals("Valid", result.backup.records.single().name)
        assertTrue(result.warnings.any { it.contains("record with no name") })
    }

    @Test
    fun invalidEntriesAreSkippedAndCounted() {
        val result = BackupValidator.validate(
            file(
                records = listOf(
                    record(
                        entries = listOf(
                            entry(id = 1, name = "Good"),
                            entry(id = 2, name = " "),
                            entry(id = 3, amountMinor = 0),
                            entry(id = 4, type = 7),
                        ),
                    ),
                ),
            ),
            now,
        )
        assertEquals(1, result.backup.records.single().entries.size)
        assertEquals(3, result.skippedEntries)
    }

    @Test
    fun unusualDatesAreClampedToToday() {
        val result = BackupValidator.validate(
            file(records = listOf(record(entries = listOf(entry(entryDate = now + 10L * 365 * 86_400_000))))),
            now,
        )
        assertEquals(now, result.backup.records.single().entries.single().entryDate)
        assertTrue(result.warnings.any { it.contains("unusual date") })
    }

    @Test
    fun duplicateWarningsAreCollapsed() {
        val weird = now + 10L * 365 * 86_400_000
        val result = BackupValidator.validate(
            file(
                records = listOf(
                    record(
                        entries = listOf(
                            entry(id = 1, name = "Odd", entryDate = weird),
                            entry(id = 2, name = "Odd", entryDate = weird),
                        ),
                    ),
                ),
            ),
            now,
        )
        assertEquals(1, result.warnings.count { it.contains("unusual date") })
    }

    @Test
    fun missingCategoryReferenceIsCleared() {
        val result = BackupValidator.validate(
            file(records = listOf(record(entries = listOf(entry(categoryId = 99))))),
            now,
        )
        assertNull(result.backup.records.single().entries.single().categoryId)
        assertTrue(result.warnings.any { it.contains("missing category") })
    }

    @Test
    fun knownCategoryReferenceIsKept() {
        val result = BackupValidator.validate(
            file(
                categories = listOf(BackupCategory(id = 5, name = "Food")),
                records = listOf(record(entries = listOf(entry(categoryId = 5)))),
            ),
            now,
        )
        assertEquals(5L, result.backup.records.single().entries.single().categoryId)
    }

    @Test
    fun unknownCurrencyFallsBackToBdt() {
        val result = BackupValidator.validate(file(currency = "XYZ"), now)
        assertEquals("BDT", result.backup.currencyCode)
        assertTrue(result.warnings.any { it.contains("Unknown currency") })
    }

    @Test
    fun namesAreTrimmedAndCapped() {
        val longName = "x".repeat(200)
        val result = BackupValidator.validate(
            file(records = listOf(record(name = "  Tour  ", entries = listOf(entry(name = " $longName "))))),
            now,
        )
        assertEquals("Tour", result.backup.records.single().name)
        assertEquals(120, result.backup.records.single().entries.single().name.length)
    }

    @Test
    fun blankNotesBecomeNull() {
        val raw = file(
            records = listOf(
                record().copy(
                    note = "  ",
                    entries = listOf(entry().copy(note = "")),
                ),
            ),
        )
        val result = BackupValidator.validate(raw, now)
        assertNull(result.backup.records.single().note)
        assertNull(result.backup.records.single().entries.single().note)
    }

    @Test
    fun categoryTypeIsCoerced() {
        val result = BackupValidator.validate(
            file(categories = listOf(BackupCategory(id = 1, name = "Weird", type = 9))),
            now,
        )
        assertEquals(2, result.backup.categories.single().type)
    }
}
