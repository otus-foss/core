package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.THURSDAY
import kotlinx.datetime.DayOfWeek.TUESDAY
import kotlin.test.Test
import kotlin.test.assertEquals

/** The yearly examples of RFC 5545, section 3.8.5.3, and week numbers it describes. */
class RfcYearlyTest {
    private fun dates(
        start: String,
        rule: RecurrenceRule,
        to: String = "2006-12-31",
    ) = series("${start}T09:00:00", rule).dates("1996-01-01", to)

    @Test
    fun juneAndJulyForTenOccurrences() =
        assertEquals(
            (1997..2001).flatMap { listOf("$it-06-10", "$it-07-10") },
            dates("1997-06-10", RecurrenceRule(Frequency.Yearly, byMonth = listOf(6, 7), count = 10)),
        )

    @Test
    fun threeMonthsEveryOtherYear() =
        assertEquals(
            listOf("1997-03-10") + listOf(1999, 2001, 2003).flatMap { listOf("$it-01-10", "$it-02-10", "$it-03-10") },
            dates(
                "1997-03-10",
                RecurrenceRule(Frequency.Yearly, interval = 2, byMonth = listOf(1, 2, 3), count = 10),
            ),
        )

    @Test
    fun numberedDaysOfEveryThirdYear() =
        assertEquals(
            (
                "1997-01-01 1997-04-10 1997-07-19 2000-01-01 2000-04-09 " +
                    "2000-07-18 2003-01-01 2003-04-10 2003-07-19 2006-01-01"
            ).split(" "),
            dates(
                "1997-01-01",
                RecurrenceRule(Frequency.Yearly, interval = 3, count = 10, byYearDay = listOf(1, 100, 200)),
            ),
        )

    @Test
    fun theTwentiethMondayOfTheYear() =
        assertEquals(
            listOf("1997-05-19", "1998-05-18", "1999-05-17"),
            dates("1997-05-19", RecurrenceRule(Frequency.Yearly, byDay = listOf(NDay(MONDAY, 20)))).take(3),
        )

    @Test
    fun mondayOfWeekTwenty() =
        assertEquals(
            listOf("1997-05-12", "1998-05-11", "1999-05-17"),
            dates(
                "1997-05-12",
                RecurrenceRule(Frequency.Yearly, byWeekNo = listOf(20), byDay = days(MONDAY)),
            ).take(3),
        )

    @Test
    fun aWeekNumberTakesTheStartsWeekdayWhenNoneIsNamed() =
        assertEquals(
            listOf("1997-05-13", "1998-05-12", "1999-05-18"),
            dates("1997-05-13", RecurrenceRule(Frequency.Yearly, byWeekNo = listOf(20))).take(3),
        )

    @Test
    fun weekOneCanStartInTheYearBeforeAndTheLastWeekEndInTheNext() {
        val first = RecurrenceRule(Frequency.Yearly, byWeekNo = listOf(1), byDay = days(MONDAY))
        assertEquals(
            listOf("2025-12-29", "2027-01-04", "2028-01-03", "2029-01-01", "2029-12-31"),
            series("2025-12-29T09:00:00", first).dates("2025-12-01", "2030-01-02"),
        )
        val last = RecurrenceRule(Frequency.Yearly, byWeekNo = listOf(-1), byDay = days(THURSDAY))
        assertEquals(
            listOf("2026-12-31", "2027-12-30", "2028-12-28"),
            series("2026-12-31T09:00:00", last).dates("2026-01-01", "2028-12-31"),
        )
    }

    @Test
    fun everyThursdayInMarch() =
        assertEquals(
            listOf("13", "20", "27").map { "1997-03-$it" } +
                listOf("05", "12", "19", "26").map { "1998-03-$it" } +
                listOf("04", "11", "18", "25").map { "1999-03-$it" },
            dates(
                "1997-03-13",
                RecurrenceRule(Frequency.Yearly, byMonth = listOf(3), byDay = days(THURSDAY)),
            ).take(11),
        )

    @Test
    fun everyThursdayOfTheSummer() {
        val rule = RecurrenceRule(Frequency.Yearly, byMonth = listOf(6, 7, 8), byDay = days(THURSDAY))
        val dates = dates("1997-06-05", rule, to = "1998-12-31")
        assertEquals(26, dates.size)
        assertEquals(listOf("1997-08-28", "1998-06-04"), dates.subList(12, 14))
    }

    @Test
    fun electionDay() =
        assertEquals(
            listOf("1996-11-05", "2000-11-07", "2004-11-02"),
            dates(
                "1996-11-05",
                RecurrenceRule(
                    Frequency.Yearly,
                    interval = 4,
                    byMonth = listOf(11),
                    byDay = days(TUESDAY),
                    byMonthDay = (2..8).toList(),
                ),
            ),
        )

    // JSCalendar adds the start's month to a yearly rule that only names a day of the month.
    @Test
    fun aDayOfTheMonthAloneStaysInTheStartsMonth() =
        assertEquals(
            listOf("1997-06-15", "1998-06-15", "1999-06-15"),
            dates("1997-06-15", RecurrenceRule(Frequency.Yearly, byMonthDay = listOf(15))).take(3),
        )

    @Test
    fun aYearDayOutsideTheNamedWeekIsNotTaken() {
        val rule = RecurrenceRule(Frequency.Yearly, byYearDay = listOf(1, 100), byWeekNo = listOf(15))
        assertEquals(listOf("2026-04-10", "2029-04-10"), dates("2026-04-10", rule, to = "2029-12-31"))
    }
}
