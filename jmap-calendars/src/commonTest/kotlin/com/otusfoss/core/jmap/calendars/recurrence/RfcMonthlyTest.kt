package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.DayOfWeek.FRIDAY
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.SATURDAY
import kotlinx.datetime.DayOfWeek.SUNDAY
import kotlinx.datetime.DayOfWeek.THURSDAY
import kotlinx.datetime.DayOfWeek.TUESDAY
import kotlinx.datetime.DayOfWeek.WEDNESDAY
import kotlin.test.Test
import kotlin.test.assertEquals

/** The monthly examples of RFC 5545, section 3.8.5.3, at 9:00 from the dates it uses. */
class RfcMonthlyTest {
    private fun dates(
        start: String,
        rule: RecurrenceRule,
        to: String = "2001-12-31",
    ) = series("${start}T09:00:00", rule).dates("1997-01-01", to)

    private fun monthly(
        interval: Int = 1,
        byDay: List<NDay> = emptyList(),
        byMonthDay: List<Int> = emptyList(),
        count: Int? = null,
        bySetPosition: List<Int> = emptyList(),
    ) = RecurrenceRule(
        Frequency.Monthly,
        interval = interval,
        byDay = byDay,
        byMonthDay = byMonthDay,
        count = count,
        bySetPosition = bySetPosition,
    )

    private val first10 = "1997-09-05 1997-10-03 1997-11-07 1997-12-05 1998-01-02 1998-02-06 1998-03-06 1998-04-03"

    @Test
    fun theFirstFridayForTenMonthsAndUntilChristmas() {
        val rule = monthly(byDay = listOf(NDay(FRIDAY, 1)))
        assertEquals(
            "$first10 1998-05-01 1998-06-05".split(" "),
            dates("1997-09-05", rule.copy(count = 10)),
        )
        assertEquals(
            first10.split(" ").take(4),
            dates("1997-09-05", rule.copy(until = at("1997-12-23T19:00:00"))),
        )
    }

    @Test
    fun theFirstAndLastSundayOfEveryOtherMonth() =
        assertEquals(
            (
                "1997-09-07 1997-09-28 1997-11-02 1997-11-30 1998-01-04 " +
                    "1998-01-25 1998-03-01 1998-03-29 1998-05-03 1998-05-31"
            ).split(" "),
            dates(
                "1997-09-07",
                monthly(interval = 2, count = 10, byDay = listOf(NDay(SUNDAY, 1), NDay(SUNDAY, -1))),
            ),
        )

    @Test
    fun theSecondToLastMondayForSixMonths() =
        assertEquals(
            "1997-09-22 1997-10-20 1997-11-17 1997-12-22 1998-01-19 1998-02-16".split(" "),
            dates("1997-09-22", monthly(count = 6, byDay = listOf(NDay(MONDAY, -2)))),
        )

    @Test
    fun daysCountedFromTheEndOfTheMonth() {
        assertEquals(
            "1997-09-28 1997-10-29 1997-11-28 1997-12-29 1998-01-29 1998-02-26".split(" "),
            dates("1997-09-28", monthly(byMonthDay = listOf(-3))).take(6),
        )
        assertEquals(
            (
                "1997-09-30 1997-10-01 1997-10-31 1997-11-01 1997-11-30 " +
                    "1997-12-01 1997-12-31 1998-01-01 1998-01-31 1998-02-01"
            ).split(" "),
            dates("1997-09-30", monthly(count = 10, byMonthDay = listOf(1, -1))),
        )
    }

    @Test
    fun severalDaysOfAMonth() {
        assertEquals(
            (
                "1997-09-02 1997-09-15 1997-10-02 1997-10-15 1997-11-02 " +
                    "1997-11-15 1997-12-02 1997-12-15 1998-01-02 1998-01-15"
            ).split(" "),
            dates("1997-09-02", monthly(count = 10, byMonthDay = listOf(2, 15))),
        )
        assertEquals(
            listOf("10", "11", "12", "13", "14", "15").map { "1997-09-$it" } +
                listOf("10", "11", "12", "13").map { "1999-03-$it" },
            dates("1997-09-10", monthly(interval = 18, count = 10, byMonthDay = (10..15).toList())),
        )
    }

    @Test
    fun everyTuesdayOfEveryOtherMonth() =
        assertEquals(
            listOf("02", "09", "16", "23", "30").map { "1997-09-$it" } +
                listOf("04", "11", "18", "25").map { "1997-11-$it" } +
                listOf("06", "13", "20", "27").map { "1998-01-$it" } +
                listOf("03", "10", "17", "24", "31").map { "1998-03-$it" },
            dates("1997-09-02", monthly(interval = 2, byDay = days(TUESDAY))).take(18),
        )

    @Test
    fun everyFridayThe13th() {
        val start = "1997-09-02T09:00:00"
        val event =
            series(
                start,
                monthly(byDay = days(FRIDAY), byMonthDay = listOf(13)),
                """{"recurrenceOverrides": {"$start": {"excluded": true}}}""",
            )
        assertEquals(
            "1998-02-13 1998-03-13 1998-11-13 1999-08-13 2000-10-13".split(" "),
            event.dates("1997-01-01", "2000-12-31"),
        )
    }

    @Test
    fun theSaturdayAfterTheFirstSunday() =
        assertEquals(
            (
                "1997-09-13 1997-10-11 1997-11-08 1997-12-13 1998-01-10 " +
                    "1998-02-07 1998-03-07 1998-04-11 1998-05-09 1998-06-13"
            ).split(" "),
            dates("1997-09-13", monthly(byDay = days(SATURDAY), byMonthDay = (7..13).toList())).take(10),
        )

    @Test
    fun theThirdTuesdayWednesdayOrThursday() =
        assertEquals(
            listOf("1997-09-04", "1997-10-07", "1997-11-06"),
            dates(
                "1997-09-04",
                monthly(count = 3, byDay = days(TUESDAY, WEDNESDAY, THURSDAY), bySetPosition = listOf(3)),
            ),
        )

    @Test
    fun theSecondToLastWorkday() =
        assertEquals(
            "1997-09-29 1997-10-30 1997-11-27 1997-12-30 1998-01-29 1998-02-26 1998-03-30".split(" "),
            dates(
                "1997-09-29",
                monthly(byDay = days(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY), bySetPosition = listOf(-2)),
            ).take(7),
        )

    @Test
    fun aDateTheMonthLacksIsPassedOver() =
        assertEquals(
            "2007-01-15 2007-01-30 2007-02-15 2007-03-15 2007-03-30".split(" "),
            series("2007-01-15T09:00:00", monthly(count = 5, byMonthDay = listOf(15, 30)))
                .dates("2007-01-01", "2007-12-31"),
        )
}
