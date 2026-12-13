package com.muhib68442.trackmint.core.filter

import com.muhib68442.trackmint.domain.model.RecordSummary

/** Ordering options for the records list. */
enum class RecordSort(val label: String) {
    UPDATED("Recently updated"),
    NAME("Name A–Z"),
    HIGHEST("Most left"),
    LOWEST("Least left"),
    OLDEST("Oldest first"),
}

/** Pure filtering and sorting for records; totals are never altered here. */
object RecordFilter {

    fun filterAndSort(
        records: List<RecordSummary>,
        query: String,
        sort: RecordSort,
    ): List<RecordSummary> {
        val needle = query.trim()
        val matches = if (needle.isEmpty()) {
            records
        } else {
            records.filter { record ->
                record.name.contains(needle, ignoreCase = true) ||
                    record.note?.contains(needle, ignoreCase = true) == true
            }
        }
        return when (sort) {
            RecordSort.UPDATED -> matches.sortedWith(
                compareByDescending<RecordSummary> { it.updatedAt }.thenByDescending { it.id },
            )
            RecordSort.NAME -> matches.sortedWith(
                Comparator<RecordSummary> { a, b -> a.name.compareTo(b.name, ignoreCase = true) }
                    .thenBy { it.id },
            )
            RecordSort.HIGHEST -> matches.sortedWith(
                compareByDescending<RecordSummary> { it.remainingMinor }.thenBy { it.name.lowercase() },
            )
            RecordSort.LOWEST -> matches.sortedWith(
                compareBy<RecordSummary> { it.remainingMinor }.thenBy { it.name.lowercase() },
            )
            RecordSort.OLDEST -> matches.sortedWith(
                compareBy<RecordSummary> { it.updatedAt }.thenBy { it.id },
            )
        }
    }
}
