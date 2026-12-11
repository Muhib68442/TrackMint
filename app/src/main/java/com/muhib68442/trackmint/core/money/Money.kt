package com.muhib68442.trackmint.core.money

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

/**
 * Money helpers. Amounts are stored as integer minor units (e.g. cents/paisa),
 * never as floating point.
 */
object Money {

    /** Formats minor units for display, e.g. `1_234_56` -> "৳ 1,234.56". */
    fun format(minor: Long, currency: Currency): String {
        val negative = minor < 0
        val divisor = BigDecimal.TEN.pow(currency.decimals)
        val major = BigDecimal(minor).abs()
            .divide(divisor, currency.decimals, RoundingMode.HALF_UP)

        val numberFormat = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            minimumFractionDigits = currency.decimals
            maximumFractionDigits = currency.decimals
            isGroupingUsed = true
        }
        val number = numberFormat.format(major)
        val prefix = if (currency.symbol.isBlank()) "" else "${currency.symbol} "
        return (if (negative) "-" else "") + prefix + number
    }

    /** Formats an absolute value with an explicit sign, e.g. "-৳ 80.00". */
    fun formatSigned(minor: Long, currency: Currency): String {
        val sign = if (minor < 0) "-" else "+"
        return sign + format(kotlin.math.abs(minor), currency)
    }

    /** Plain machine-ish value for editing, e.g. 123456 minor BDT -> "1234.56". */
    fun toPlainString(minor: Long, currency: Currency): String =
        BigDecimal(minor)
            .movePointLeft(currency.decimals)
            .setScale(currency.decimals, RoundingMode.UNNECESSARY)
            .toPlainString()

    /**
     * Parses user input into minor units. Accepts grouping separators and a
     * leading sign. Returns null when the input is not a valid amount.
     */
    fun parse(input: String, currency: Currency): Long? {
        val cleaned = input.trim()
            .replace(",", "")
            .replace(" ", "")
        if (cleaned.isEmpty()) return null

        val decimal = cleaned.toBigDecimalOrNull() ?: return null
        if (decimal < BigDecimal.ZERO) return null

        return try {
            decimal
                .setScale(currency.decimals, RoundingMode.UNNECESSARY)
                .movePointRight(currency.decimals)
                .longValueExact()
        } catch (_: ArithmeticException) {
            null
        }
    }
}
