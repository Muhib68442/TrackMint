package com.muhib68442.trackmint.core.money

/**
 * Supported display currencies. Amounts are always stored as integer minor
 * units; [decimals] defines how many fraction digits one major unit has.
 */
enum class Currency(
    val code: String,
    val symbol: String,
    val decimals: Int,
) {
    BDT("BDT", "\u09F3", 2),
    INR("INR", "\u20B9", 2),
    USD("USD", "$", 2),
    EUR("EUR", "\u20AC", 2),
    CAD("CAD", "C$", 2),
    GBP("GBP", "\u00A3", 2),
    JPY("JPY", "\u00A5", 0),
    OTHERS("Others", "", 2);

    companion object {
        fun fromCode(code: String?): Currency =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BDT
    }
}
