package com.muhib68442.trackmint.core.time

import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class DatePickerConversionTest {

    @Test
    fun `picker millis round-trip to the same date`() {
        val date = LocalDate.of(2026, 3, 29)
        assertEquals(date, Dates.utcMillisToDate(Dates.dateToUtcMillis(date)))
    }

    @Test
    fun `local noon keeps the calendar date in any zone`() {
        val date = LocalDate.of(2026, 12, 31)
        listOf("UTC", "Asia/Dhaka", "America/Los_Angeles", "Pacific/Kiritimati").forEach { zone ->
            val millis = Dates.dateNoonMillis(date, ZoneId.of(zone))
            assertEquals(date, Dates.toLocalDate(millis, ZoneId.of(zone)))
        }
    }
}
