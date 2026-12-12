package com.muhib68442.trackmint.core.share

import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.domain.model.EntryType

/** One entry prepared for an invoice, with an already-formatted date. */
data class InvoiceLine(
    val name: String,
    val type: EntryType,
    val amountMinor: Long,
    val dateLabel: String,
)

/**
 * Builds a plain-text, invoice-style summary of a record that can be copied or
 * shared through any messaging app. Deliberately free of markdown tables so it
 * reads well everywhere.
 */
object InvoiceFormatter {

    fun build(
        recordName: String,
        recordId: Long?,
        note: String?,
        generatedLabel: String,
        lines: List<InvoiceLine>,
        depositsMinor: Long,
        expensesMinor: Long,
        currency: Currency,
    ): String {
        val deposits = lines.filter { it.type == EntryType.DEPOSIT }
        val expenses = lines.filter { it.type == EntryType.EXPENSE }
        val remaining = depositsMinor - expensesMinor

        return buildString {
            appendLine("TRACKMINT · RECORD INVOICE")
            appendLine("Record: $recordName")
            recordId?.let { appendLine("Record no: #$it") }
            note?.trim()?.takeIf { it.isNotEmpty() }?.let { appendLine("Note: $it") }
            appendLine("Generated: $generatedLabel")

            if (lines.isEmpty()) {
                appendLine()
                appendLine("No entries yet.")
            } else {
                appendSection("DEPOSITS", deposits, currency)
                appendSection("EXPENSES", expenses, currency)
            }

            appendLine()
            appendLine("--------------------------------")
            appendLine("Deposits   ${Money.format(depositsMinor, currency)}")
            appendLine("Expenses   ${Money.format(expensesMinor, currency)}")
            appendLine("Remaining  ${Money.format(remaining, currency)}")
            appendLine("--------------------------------")
            appendLine()
            append("Shared from TrackMint")
        }
    }

    private fun StringBuilder.appendSection(
        title: String,
        lines: List<InvoiceLine>,
        currency: Currency,
    ) {
        if (lines.isEmpty()) return
        appendLine()
        appendLine(title)
        lines.forEach { line ->
            val sign = if (line.type == EntryType.DEPOSIT) "+" else "-"
            val date = line.dateLabel.trim().takeIf { it.isNotEmpty() }?.let { " · $it" }.orEmpty()
            appendLine("$sign ${Money.format(line.amountMinor, currency)}  ${line.name}$date")
        }
    }
}
