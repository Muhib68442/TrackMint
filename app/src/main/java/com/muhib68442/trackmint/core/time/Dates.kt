package com.muhib68442.trackmint.core.time

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Local-date helpers. Times are epoch millis in the device timezone. */
object Dates {

    fun zone(): ZoneId = ZoneId.systemDefault()

    fun today(zone: ZoneId = zone()): LocalDate = LocalDate.now(zone)

    /**
     * Default timestamp for new entries: local noon, so the date stays stable
     * across timezone/DST changes.
     */
    fun todayNoonMillis(zone: ZoneId = zone()): Long =
        today(zone).atTime(LocalTime.NOON).atZone(zone).toInstant().toEpochMilli()

    fun startOfDayMillis(date: LocalDate, zone: ZoneId = zone()): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    fun endOfDayMillis(date: LocalDate, zone: ZoneId = zone()): Long =
        date.atTime(LocalTime.MAX).atZone(zone).toInstant().toEpochMilli()

    fun toLocalDate(epochMillis: Long, zone: ZoneId = zone()): LocalDate =
        Instant.ofEpochMilli(epochMillis).atZone(zone).toLocalDate()

    fun monthKey(epochMillis: Long, zone: ZoneId = zone()): String =
        toLocalDate(epochMillis, zone).let { "%04d-%02d".format(it.year, it.monthValue) }
}
