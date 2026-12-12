package com.muhib68442.trackmint.core.time

import com.muhib68442.trackmint.domain.model.StatsRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StatsRangesTest {

    private val today = LocalDate.of(2026, 12, 12)

    private fun startDate(range: StatsRange): LocalDate =
        Dates.toLocalDate(StatsRanges.bounds(range, today).first)

    private fun endDate(range: StatsRange): LocalDate =
        Dates.toLocalDate(StatsRanges.bounds(range, today).last)

    @Test
    fun `this month starts on the first and ends today`() {
        assertEquals(LocalDate.of(2026, 12, 1), startDate(StatsRange.THIS_MONTH))
        assertEquals(today, endDate(StatsRange.THIS_MONTH))
    }

    @Test
    fun `last month covers the whole previous calendar month`() {
        assertEquals(LocalDate.of(2026, 11, 1), startDate(StatsRange.LAST_MONTH))
        assertEquals(LocalDate.of(2026, 11, 30), endDate(StatsRange.LAST_MONTH))
    }

    @Test
    fun `last month handles month lengths across a year boundary`() {
        val februaryToday = LocalDate.of(2026, 3, 5)
        val range = StatsRanges.bounds(StatsRange.LAST_MONTH, februaryToday)
        assertEquals(LocalDate.of(2026, 2, 1), Dates.toLocalDate(range.first))
        assertEquals(LocalDate.of(2026, 2, 28), Dates.toLocalDate(range.last))
    }

    @Test
    fun `last three months includes the current month`() {
        assertEquals(LocalDate.of(2026, 10, 1), startDate(StatsRange.LAST_3_MONTHS))
        assertEquals(today, endDate(StatsRange.LAST_3_MONTHS))
    }

    @Test
    fun `last six months starts five months back`() {
        assertEquals(LocalDate.of(2026, 7, 1), startDate(StatsRange.LAST_6_MONTHS))
        assertEquals(today, endDate(StatsRange.LAST_6_MONTHS))
    }

    @Test
    fun `this year starts on january first`() {
        assertEquals(LocalDate.of(2026, 1, 1), startDate(StatsRange.THIS_YEAR))
        assertEquals(today, endDate(StatsRange.THIS_YEAR))
    }

    @Test
    fun `all time is unbounded`() {
        val range = StatsRanges.bounds(StatsRange.ALL_TIME, today)
        assertEquals(0L, range.first)
        assertEquals(Long.MAX_VALUE, range.last)
    }

    @Test
    fun `every preset produces a non-empty inclusive range`() {
        StatsRange.entries.forEach { range ->
            val bounds = StatsRanges.bounds(range, today)
            assertTrue("$range has an inverted range", bounds.first <= bounds.last)
        }
    }
}
