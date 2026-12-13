package com.muhib68442.trackmint.core.filter

import com.muhib68442.trackmint.domain.model.Entry
import com.muhib68442.trackmint.domain.model.EntryType
import org.junit.Assert.assertEquals
import org.junit.Test

class EntryFilterTest {

    private fun entry(
        id: Long,
        name: String,
        type: EntryType = EntryType.EXPENSE,
        note: String? = null,
        categoryId: Long? = null,
        amount: Long = 100,
        date: Long = id,
    ) = Entry(
        id = id,
        recordId = 1,
        name = name,
        type = type,
        amountMinor = amount,
        categoryId = categoryId,
        entryDate = date,
        note = note,
        createdAt = id,
        updatedAt = id,
        sortOrder = id.toInt(),
    )

    private val entries = listOf(
        entry(1, "Lunch", note = "With team", categoryId = 10, amount = 200, date = 30),
        entry(2, "Salary", type = EntryType.DEPOSIT, categoryId = 20, amount = 900, date = 10),
        entry(3, "Bus", categoryId = 11, amount = 50, date = 20),
        entry(4, "Coffee", note = "Team meeting", categoryId = 10, amount = 80, date = 40),
    )
    private val categoryNames = mapOf(10L to "Food", 11L to "Transport", 20L to "Income")

    private fun filter(
        query: String = "",
        type: EntryTypeFilter = EntryTypeFilter.ALL,
        categoryId: Long? = null,
        sort: EntrySort = EntrySort.NEWEST,
    ) = EntryFilter.filterAndSort(entries, query, type, categoryId, categoryNames, sort)

    @Test
    fun `blank query and no filters returns everything`() {
        assertEquals(listOf(entries[3], entries[0], entries[2], entries[1]), filter())
    }

    @Test
    fun `type filter keeps only matching direction`() {
        assertEquals(listOf(entries[1]), filter(type = EntryTypeFilter.DEPOSIT))
        assertEquals(listOf(entries[3], entries[0], entries[2]), filter(type = EntryTypeFilter.EXPENSE))
    }

    @Test
    fun `category filter keeps only that category`() {
        assertEquals(listOf(entries[3], entries[0]), filter(categoryId = 10))
    }

    @Test
    fun `query matches name note and category`() {
        assertEquals(listOf(entries[3], entries[0]), filter(query = "TEAM"))
        assertEquals(listOf(entries[3], entries[0]), filter(query = "food"))
        assertEquals(listOf(entries[2]), filter(query = "transport"))
    }

    @Test
    fun `filters combine`() {
        assertEquals(
            listOf(entries[3]),
            filter(query = "coffee", type = EntryTypeFilter.EXPENSE, categoryId = 10),
        )
        assertEquals(emptyList<Entry>(), filter(query = "coffee", categoryId = 11))
    }

    @Test
    fun `sort by date`() {
        assertEquals(listOf(entries[3], entries[0], entries[2], entries[1]), filter())
        assertEquals(
            listOf(entries[1], entries[2], entries[0], entries[3]),
            filter(sort = EntrySort.OLDEST),
        )
    }

    @Test
    fun `sort by amount and name`() {
        assertEquals(
            listOf(entries[1], entries[0], entries[3], entries[2]),
            filter(sort = EntrySort.HIGHEST),
        )
        assertEquals(
            listOf(entries[2], entries[3], entries[0], entries[1]),
            filter(sort = EntrySort.LOWEST),
        )
        assertEquals(
            listOf(entries[2], entries[3], entries[0], entries[1]),
            filter(sort = EntrySort.NAME),
        )
    }
}
