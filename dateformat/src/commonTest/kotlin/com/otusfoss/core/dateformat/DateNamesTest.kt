package com.otusfoss.core.dateformat

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DateNamesTest {
    private val date = LocalDate(2026, 10, 8)
    private val dayFirst = DateFormatter(DateFormatPreference.DayMonthYearDots)
    private val monthFirst = DateFormatter(DateFormatPreference.MonthDayYearSlashes)

    @Test
    fun theDateFormatChoosesWhetherTheDayOrTheMonthComesFirst() {
        assertEquals("8 Oct", DateFormatter(DateFormatPreference.DayMonthYearDots).formatNamedDay(date))
        assertEquals("8 Oct 2026", DateFormatter(DateFormatPreference.DayMonthYearSlashes).formatNamedDay(date, true))
        assertEquals("Oct 8", DateFormatter(DateFormatPreference.MonthDayYearSlashes).formatNamedDay(date))
        assertEquals("Oct 8, 2026", DateFormatter(DateFormatPreference.YearMonthDayDashes).formatNamedDay(date, true))
    }

    @Test
    fun weekdaysAndTimesAreShort() {
        assertEquals("Thu", shortWeekday(date.dayOfWeek))
        assertEquals("8:05", clockTime(LocalTime(8, 5)))
        assertEquals("17:50", clockTime(LocalTime(17, 50)))
    }

    @Test
    fun timesInAColumnPadTheHour() {
        assertEquals("08:05", paddedClockTime(LocalTime(8, 5)))
        assertEquals("00:00", paddedClockTime(LocalTime(0, 0)))
        assertEquals("17:50", paddedClockTime(LocalTime(17, 50)))
    }

    @Test
    fun headingsWriteTheWeekdayAndMonthOut() {
        assertEquals("Thursday, 8 October", dayFirst.formatLongDay(date))
        assertEquals("Thursday, 8 October 2026", dayFirst.formatLongDay(date, withYear = true))
        assertEquals("Thursday, October 8", monthFirst.formatLongDay(date))
        assertEquals("Thursday, October 8, 2026", monthFirst.formatLongDay(date, withYear = true))
        assertEquals("8 October 2026", dayFirst.formatLongDay(date, withYear = true, withWeekday = false))
        assertEquals("October 8, 2026", monthFirst.formatLongDay(date, withYear = true, withWeekday = false))
    }

    @Test
    fun daysNameASharedMonthOnce() {
        val sameMonth = LocalDate(2026, 10, 10)
        val nextMonth = LocalDate(2026, 11, 1)
        assertEquals("8 to 10 October", dayFirst.formatDays(date, sameMonth))
        assertEquals("October 8 to 10", monthFirst.formatDays(date, sameMonth))
        assertEquals("8 October to 1 November", dayFirst.formatDays(date, nextMonth))
        assertEquals("October 8 to November 1", monthFirst.formatDays(date, nextMonth))
        assertEquals("8 October", dayFirst.formatDays(date, date))
        assertEquals("October 8", monthFirst.formatDays(date, date))
    }

    @Test
    fun recentDaysAreYesterdayThenTheWeekday() {
        val formatter = DateFormatter(DateFormatPreference.DayMonthYearDots)
        assertEquals("Yesterday", formatter.formatRecentDay(LocalDate(2026, 10, 7), date))
        assertEquals("Fri", formatter.formatRecentDay(LocalDate(2026, 10, 2), date))
        assertNull(formatter.formatRecentDay(LocalDate(2026, 10, 1), date))
        assertNull(formatter.formatRecentDay(date, date))
    }
}
