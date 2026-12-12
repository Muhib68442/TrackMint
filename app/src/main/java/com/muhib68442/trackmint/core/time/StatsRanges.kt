package com.muhib68442.trackmint.core.time

import com.muhib68442.trackmint.domain.model.StatsRange
import java.time.LocalDate

/**
 * Converts a [StatsRange] preset into inclusive start/end epoch-millis bounds,
 * computed in the device timezone.
 */
object StatsRanges {

    fun bounds(range: StatsRange, today: LocalDate = Dates.today()): LongRange {
        val zone = Dates.zone()
        val (startDate, endDate) = when (range) {
            StatsRange.THIS_MONTH -> today.withDayOfMonth(1) to today

            StatsRange.LAST_MONTH -> {
                val start = today.minusMonths(1).withDayOfMonth(1)
                start to start.withDayOfMonth(start.lengthOfMonth())
            }

            StatsRange.LAST_3_MONTHS -> today.minusMonths(2).withDayOfMonth(1) to today
            StatsRange.LAST_6_MONTHS -> today.minusMonths(5).withDayOfMonth(1) to today
            StatsRange.THIS_YEAR -> today.withDayOfYear(1) to today
            StatsRange.ALL_TIME -> return 0L..Long.MAX_VALUE
        }
        return Dates.startOfDayMillis(startDate, zone)..Dates.endOfDayMillis(endDate, zone)
    }
}
