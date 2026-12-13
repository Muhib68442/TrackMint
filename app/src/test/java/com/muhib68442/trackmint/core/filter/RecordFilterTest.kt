package com.muhib68442.trackmint.core.filter

import com.muhib68442.trackmint.domain.model.RecordSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class RecordFilterTest {

    private fun record(
        id: Long,
        name: String,
        note: String? = null,
        updated: Long = id,
        left: Long = 0,
    ) = RecordSummary(id, name, note, updated, depositMinor = left + 50, expenseMinor = 50)

    private val records = listOf(
        record(1, "Trip", "Flight and hotel", updated = 30, left = 400),
        record(2, "House", "Rent", updated = 10, left = 900),
        record(3, "trip to Cox", null, updated = 20, left = 100),
    )

    @Test
    fun `blank query returns everything`() {
        assertEquals(
            listOf(records[0], records[2], records[1]),
            RecordFilter.filterAndSort(records, "  ", RecordSort.UPDATED),
        )
    }

    @Test
    fun `query matches names and notes ignoring case`() {
        assertEquals(
            listOf(records[0], records[2]),
            RecordFilter.filterAndSort(records, "TRIP", RecordSort.UPDATED),
        )
        assertEquals(
            listOf(records[1]),
            RecordFilter.filterAndSort(records, "rent", RecordSort.UPDATED),
        )
    }

    @Test
    fun `sort by update time`() {
        assertEquals(
            listOf(records[0], records[2], records[1]),
            RecordFilter.filterAndSort(records, "", RecordSort.UPDATED),
        )
        assertEquals(
            listOf(records[1], records[2], records[0]),
            RecordFilter.filterAndSort(records, "", RecordSort.OLDEST),
        )
    }

    @Test
    fun `sort by name ignoring case`() {
        assertEquals(
            listOf(records[1], records[0], records[2]),
            RecordFilter.filterAndSort(records, "", RecordSort.NAME),
        )
    }

    @Test
    fun `sort by remaining amount`() {
        assertEquals(
            listOf(records[1], records[0], records[2]),
            RecordFilter.filterAndSort(records, "", RecordSort.HIGHEST),
        )
        assertEquals(
            listOf(records[2], records[0], records[1]),
            RecordFilter.filterAndSort(records, "", RecordSort.LOWEST),
        )
    }

    @Test
    fun `no matches returns empty list`() {
        assertEquals(emptyList<RecordSummary>(), RecordFilter.filterAndSort(records, "zzz", RecordSort.NAME))
    }
}
