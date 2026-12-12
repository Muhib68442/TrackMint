package com.muhib68442.trackmint.core.backup

import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.time.Dates
import com.muhib68442.trackmint.domain.model.EntryType
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.ZoneId

/** One flattened entry for spreadsheet export. */
data class CsvRow(
    val recordName: String,
    val entryName: String,
    val type: EntryType,
    val amountMinor: Long,
    val dateMillis: Long,
    val categoryName: String? = null,
    val note: String? = null,
)

/**
 * Builds an RFC 4180 style CSV with a BOM-friendly header (the BOM itself is
 * added by the file writer) and guards against spreadsheet formula injection.
 */
object CsvExporter {

    private const val HEADER = "record,entry,type,amount,currency,date,category,note"
    private const val INJECTION_PREFIXES = "=+-@\t\r"

    fun build(
        rows: List<CsvRow>,
        currency: Currency,
        zone: ZoneId = ZoneId.systemDefault(),
    ): String = buildString {
        appendLine(HEADER)
        rows.forEach { row ->
            val amount = BigDecimal(row.amountMinor)
                .movePointLeft(currency.decimals)
                .setScale(currency.decimals, RoundingMode.UNNECESSARY)
                .toPlainString()
            val cells = listOf(
                row.recordName,
                row.entryName,
                if (row.type == EntryType.DEPOSIT) "deposit" else "expense",
                amount,
                currency.code,
                Dates.toLocalDate(row.dateMillis, zone).toString(),
                row.categoryName.orEmpty(),
                row.note.orEmpty(),
            )
            append(cells.joinToString(",") { escape(it) })
            append('\n')
        }
    }

    /** Quotes where necessary and disarms formula-style cells. */
    internal fun escape(value: String): String {
        val guarded = if (value.isNotEmpty() && value[0] in INJECTION_PREFIXES) {
            "'$value"
        } else {
            value
        }
        val needsQuotes = guarded.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        if (!needsQuotes) return guarded
        return "\"" + guarded.replace("\"", "\"\"") + "\""
    }
}
