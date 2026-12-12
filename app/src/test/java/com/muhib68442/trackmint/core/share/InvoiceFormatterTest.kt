package com.muhib68442.trackmint.core.share

import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.domain.model.EntryType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InvoiceFormatterTest {

    private fun build(
        note: String? = "Summer trip",
        lines: List<InvoiceLine> = listOf(
            InvoiceLine("Advance", EntryType.DEPOSIT, 500_000, "1 Dec"),
            InvoiceLine("Hotel", EntryType.EXPENSE, 120_000, "2 Dec"),
        ),
        deposits: Long = 500_000,
        expenses: Long = 120_000,
    ): String = InvoiceFormatter.build(
        recordName = "Tour",
        recordId = 7,
        note = note,
        generatedLabel = "12 Dec 2026",
        lines = lines,
        depositsMinor = deposits,
        expensesMinor = expenses,
        currency = Currency.BDT,
    )

    @Test
    fun includesHeaderRecordAndNote() {
        val invoice = build()
        assertTrue(invoice.contains("TRACKMINT"))
        assertTrue(invoice.contains("Record: Tour"))
        assertTrue(invoice.contains("Record no: #7"))
        assertTrue(invoice.contains("Note: Summer trip"))
        assertTrue(invoice.contains("Generated: 12 Dec 2026"))
    }

    @Test
    fun listsEntriesWithSignsAndDates() {
        val invoice = build()
        assertTrue(invoice.contains("DEPOSITS"))
        assertTrue(invoice.contains("EXPENSES"))
        assertTrue(
            invoice.contains("+ ${Money.format(500_000, Currency.BDT)}  Advance · 1 Dec"),
        )
        assertTrue(
            invoice.contains("- ${Money.format(120_000, Currency.BDT)}  Hotel · 2 Dec"),
        )
    }

    @Test
    fun printsSummaryTotals() {
        val invoice = build()
        assertTrue(invoice.contains("Deposits   ${Money.format(500_000, Currency.BDT)}"))
        assertTrue(invoice.contains("Expenses   ${Money.format(120_000, Currency.BDT)}"))
        assertTrue(invoice.contains("Remaining  ${Money.format(380_000, Currency.BDT)}"))
    }

    @Test
    fun negativeRemainingIsShownWithMinus() {
        val invoice = build(expenses = 600_000)
        assertTrue(invoice.contains("Remaining  ${Money.format(-100_000, Currency.BDT)}"))
    }

    @Test
    fun omitsEmptySectionsAndNote() {
        val invoice = build(
            note = null,
            lines = listOf(InvoiceLine("Salary", EntryType.DEPOSIT, 1_000_000, "")),
            deposits = 1_000_000,
            expenses = 0,
        )
        assertFalse(invoice.contains("Note:"))
        assertFalse(invoice.contains("EXPENSES"))
        assertTrue(invoice.contains("DEPOSITS"))
        assertTrue(invoice.contains("+ ${Money.format(1_000_000, Currency.BDT)}  Salary"))
    }

    @Test
    fun handlesRecordWithoutEntries() {
        val invoice = build(lines = emptyList(), deposits = 0, expenses = 0)
        assertTrue(invoice.contains("No entries yet."))
        assertTrue(invoice.contains("Shared from TrackMint"))
    }
}
