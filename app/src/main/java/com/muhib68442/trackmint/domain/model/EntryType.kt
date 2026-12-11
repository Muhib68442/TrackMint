package com.muhib68442.trackmint.domain.model

/** Direction of an entry. */
enum class EntryType(val value: Int) {
    EXPENSE(0),
    DEPOSIT(1);

    companion object {
        fun fromValue(value: Int): EntryType =
            entries.firstOrNull { it.value == value } ?: EXPENSE
    }
}
