package com.muhib68442.trackmint.core.backup

import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.domain.model.EntryType
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class CsvExporterTest {

    private val zone = ZoneId.of("UTC")
    private val date = Instant.parse("2026-12-02T12:00:00Z").toEpochMilli()

    private fun rows() = listOf(
        CsvRow(
            recordName = "Tour",
            entryName = "Advance",
            type = EntryType.DEPOSIT,
            amountMinor = 500_000,
            dateMillis = date,
        ),
        CsvRow(
            recordName = "Tour",
            entryName = "Bus fare",
            type = EntryType.EXPENSE,
            amountMinor = 8_050,
            dateMillis = date,
            categoryName = "Transport",
            note = "Airport",
        ),
    )

    @Test
    fun writesHeaderAndRows() {
        val expected = "record,entry,type,amount,currency,date,category,note\n" +
            "Tour,Advance,deposit,5000.00,BDT,2026-12-02,,\n" +
            "Tour,Bus fare,expense,80.50,BDT,2026-12-02,Transport,Airport\n"
        assertEquals(expected, CsvExporter.build(rows(), Currency.BDT, zone))
    }

    @Test
    fun respectsCurrencyDecimals() {
        val csv = CsvExporter.build(
            listOf(
                CsvRow("Trip", "Ticket", EntryType.EXPENSE, 1_500, date),
            ),
            Currency.JPY,
            zone,
        )
        assertEquals("Trip,Ticket,expense,1500,JPY,2026-12-02,,", csv.lines()[1])
    }

    @Test
    fun quotesCommasQuotesAndNewlines() {
        val csv = CsvExporter.build(
            listOf(
                CsvRow(
                    recordName = "ACME, Inc",
                    entryName = "He said \"hi\"",
                    type = EntryType.EXPENSE,
                    amountMinor = 100,
                    dateMillis = date,
                    note = "line 1\nline 2",
                ),
            ),
            Currency.USD,
            zone,
        )
        val line = csv.lines()[1]
        assertEquals("\"ACME, Inc\",\"He said \"\"hi\"\"\",expense,1.00,USD,2026-12-02,,\"line 1", line)
        assertEquals("line 2\"", csv.lines()[2])
    }

    @Test
    fun disarmsFormulaCells() {
        assertEquals("'=SUM(A1)", CsvExporter.escape("=SUM(A1)"))
        assertEquals("'+123", CsvExporter.escape("+123"))
        assertEquals("'-123", CsvExporter.escape("-123"))
        assertEquals("'@cmd", CsvExporter.escape("@cmd"))
        assertEquals("plain", CsvExporter.escape("plain"))
    }

    @Test
    fun emptyRowsStillHaveHeader() {
        assertEquals("record,entry,type,amount,currency,date,category,note\n", CsvExporter.build(emptyList(), Currency.BDT, zone))
    }
}
