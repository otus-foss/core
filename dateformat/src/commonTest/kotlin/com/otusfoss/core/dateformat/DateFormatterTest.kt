package com.otusfoss.core.dateformat

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class DateFormatterTest {
    @Test
    fun explicitFormatsPreserveDistinctDayAndMonthAndPadNumbers() {
        val date = LocalDate(2026, 3, 9)
        val cases =
            mapOf(
                DateFormatPreference.DayMonthYearDots to "09.03.2026",
                DateFormatPreference.DayMonthYearSlashes to "09/03/2026",
                DateFormatPreference.MonthDayYearDots to "03.09.2026",
                DateFormatPreference.MonthDayYearSlashes to "03/09/2026",
                DateFormatPreference.YearMonthDayDashes to "2026-03-09",
                DateFormatPreference.YearMonthDaySlashes to "2026/03/09",
            )
        cases.forEach { (preference, expected) ->
            assertEquals(expected, DateFormatter(preference, "en-US").format(date))
            assertEquals(expected, DateFormatter(preference, "de-DE").format(date))
        }
    }

    @Test
    fun rangeDisplayKeepsBothYears() {
        val start = LocalDate(2020, 12, 30)
        val end = LocalDate(2021, 1, 3)
        val formatter = DateFormatter(DateFormatPreference.MonthDayYearDots)
        assertEquals("12.30.2020 → 01.03.2021", formatter.formatRange(start, end))
    }

    @Test
    fun dayMonthKeepsEachFormatsOrderWithoutTheYear() {
        val date = LocalDate(2026, 3, 9)
        val cases =
            mapOf(
                DateFormatPreference.DayMonthYearDots to "09.03",
                DateFormatPreference.DayMonthYearSlashes to "09/03",
                DateFormatPreference.MonthDayYearDots to "03.09",
                DateFormatPreference.MonthDayYearSlashes to "03/09",
                DateFormatPreference.YearMonthDayDashes to "03-09",
                DateFormatPreference.YearMonthDaySlashes to "03/09",
            )
        cases.forEach { (preference, expected) ->
            assertEquals(expected, DateFormatter(preference, "en-US").formatDayMonth(date))
        }
    }
}
