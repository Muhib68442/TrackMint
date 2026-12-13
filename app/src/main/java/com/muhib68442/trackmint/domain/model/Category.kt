package com.muhib68442.trackmint.domain.model

/** Which entry direction a category can be used for. */
enum class CategoryType(val value: Int, val label: String) {
    EXPENSE(0, "Expense"),
    DEPOSIT(1, "Deposit"),
    BOTH(2, "Both");

    fun appliesTo(type: EntryType): Boolean = when (this) {
        EXPENSE -> type == EntryType.EXPENSE
        DEPOSIT -> type == EntryType.DEPOSIT
        BOTH -> true
    }

    companion object {
        fun fromValue(value: Int): CategoryType =
            entries.firstOrNull { it.value == value } ?: EXPENSE
    }
}

/** A reusable label for entries, optionally scoped to one direction. */
data class Category(
    val id: Long,
    val name: String,
    val type: CategoryType,
    val colorHex: String?,
    val iconKey: String?,
    val isDefault: Boolean,
    /** Position in user-facing category lists; ties fall back to name. */
    val sortOrder: Int = 0,
)
