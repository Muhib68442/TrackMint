package com.muhib68442.trackmint.core.filter

import com.muhib68442.trackmint.domain.model.Entry
import com.muhib68442.trackmint.domain.model.EntryType

/** Direction filter for the entry list. */
enum class EntryTypeFilter(val label: String) {
    ALL("All"),
    EXPENSE("Expenses"),
    DEPOSIT("Deposits"),
}

/** Ordering options for the entry list. */
enum class EntrySort(val label: String) {
    NEWEST("Newest first"),
    OLDEST("Oldest first"),
    HIGHEST("Highest amount"),
    LOWEST("Lowest amount"),
    NAME("Name A–Z"),
}

/** Pure filtering and sorting for entries; totals are never altered here. */
object EntryFilter {

    fun filterAndSort(
        entries: List<Entry>,
        query: String,
        type: EntryTypeFilter,
        categoryId: Long?,
        categoryNames: Map<Long, String>,
        sort: EntrySort,
    ): List<Entry> {
        val needle = query.trim()
        val matches = entries.filter { entry ->
            val matchesType = when (type) {
                EntryTypeFilter.ALL -> true
                EntryTypeFilter.EXPENSE -> entry.type == EntryType.EXPENSE
                EntryTypeFilter.DEPOSIT -> entry.type == EntryType.DEPOSIT
            }
            val matchesCategory = categoryId == null || entry.categoryId == categoryId
            val matchesQuery = needle.isEmpty() ||
                entry.name.contains(needle, ignoreCase = true) ||
                entry.note?.contains(needle, ignoreCase = true) == true ||
                entry.categoryId?.let { id ->
                    categoryNames[id]?.contains(needle, ignoreCase = true) == true
                } == true
            matchesType && matchesCategory && matchesQuery
        }
        return when (sort) {
            EntrySort.NEWEST -> matches.sortedWith(
                compareByDescending<Entry> { it.entryDate }.thenByDescending { it.id },
            )
            EntrySort.OLDEST -> matches.sortedWith(
                compareBy<Entry> { it.entryDate }.thenBy { it.id },
            )
            EntrySort.HIGHEST -> matches.sortedWith(
                compareByDescending<Entry> { it.amountMinor }.thenByDescending { it.id },
            )
            EntrySort.LOWEST -> matches.sortedWith(
                compareBy<Entry> { it.amountMinor }.thenBy { it.id },
            )
            EntrySort.NAME -> matches.sortedWith(
                Comparator<Entry> { a, b -> a.name.compareTo(b.name, ignoreCase = true) }
                    .thenBy { it.id },
            )
        }
    }
}
