package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.DayOfWeek.FRIDAY
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.SUNDAY
import kotlinx.datetime.DayOfWeek.THURSDAY
import kotlinx.datetime.DayOfWeek.TUESDAY
import kotlinx.datetime.DayOfWeek.WEDNESDAY
import kotlin.test.Test
import kotlin.test.assertEquals

/** The daily and weekly examples of RFC 5545, section 3.8.5.3, at 9:00 from the dates it uses. */
class RfcDailyAndWeeklyTest {
    private fun dates(
        rule: RecurrenceRule,
        start: String = "1997-09-02",
        to: String = "1998-12-31",
    ) = series("${start}T09:00:00", rule).dates("1997-01-01", to)

    @Test
    fun dailyForTenOccurrences() =
        assertEquals(
            List(10) { "1997-09-" + (it + 2).toString().padStart(2, '0') },
            dates(RecurrenceRule(Frequency.Daily, count = 10)),
        )

    @Test
    fun dailyUntilChristmasEve() {
        val dates = dates(RecurrenceRule(Frequency.Daily, until = at("1997-12-23T19:00:00")))
        assertEquals(113, dates.size)
        assertEquals("1997-12-23", dates.last())
    }

    @Test
    fun everyOtherDayAndEveryTenDays() {
        assertEquals(
            listOf("1997-09-02", "1997-09-04", "1997-09-06", "1997-09-08"),
            dates(RecurrenceRule(Frequency.Daily, interval = 2)).take(4),
        )
        assertEquals(
            listOf("1997-09-02", "1997-09-12", "1997-09-22", "1997-10-02", "1997-10-12"),
            dates(RecurrenceRule(Frequency.Daily, interval = 10, count = 5)),
        )
    }

    @Test
    fun everyDayInJanuaryForThreeYearsBothWays() {
        val until = at("2000-01-31T09:00:00")
        val everyDay =
            days(
                *kotlinx.datetime.DayOfWeek.entries
                    .toTypedArray(),
            )
        val yearly = RecurrenceRule(Frequency.Yearly, byMonth = listOf(1), byDay = everyDay, until = until)
        val daily = RecurrenceRule(Frequency.Daily, byMonth = listOf(1), until = until)
        listOf(yearly, daily).forEach { rule ->
            val found = dates(rule, start = "1998-01-01", to = "2001-12-31")
            assertEquals(93, found.size)
            assertEquals(listOf("1998-01-31", "1999-01-01"), found.subList(30, 32))
        }
    }

    @Test
    fun weeklyForTenOccurrencesAndUntilChristmas() {
        val september = listOf("1997-09-02", "1997-09-09", "1997-09-16", "1997-09-23", "1997-09-30")
        val later = listOf("1997-10-07", "1997-10-14", "1997-10-21", "1997-10-28", "1997-11-04")
        assertEquals(september + later, dates(RecurrenceRule(Frequency.Weekly, count = 10)))
        val bounded = dates(RecurrenceRule(Frequency.Weekly, until = at("1997-12-23T19:00:00")))
        assertEquals(17, bounded.size)
        assertEquals("1997-12-23", bounded.last())
    }

    @Test
    fun everyOtherWeek() =
        assertEquals(
            listOf("1997-09-02", "1997-09-16", "1997-09-30", "1997-10-14", "1997-10-28", "1997-11-11"),
            dates(RecurrenceRule(Frequency.Weekly, interval = 2, firstDayOfWeek = SUNDAY)).take(6),
        )

    @Test
    fun tuesdaysAndThursdaysForFiveWeeks() {
        val expected =
            listOf("02", "04", "09", "11", "16", "18", "23", "25", "30").map { "1997-09-$it" } + "1997-10-02"
        val rule = RecurrenceRule(Frequency.Weekly, byDay = days(TUESDAY, THURSDAY), firstDayOfWeek = SUNDAY)
        assertEquals(expected, dates(rule.copy(until = at("1997-10-06T20:00:00"))))
        assertEquals(expected, dates(rule.copy(count = 10)))
    }

    @Test
    fun everyOtherWeekOnMondayWednesdayAndFriday() {
        val rule =
            RecurrenceRule(
                Frequency.Weekly,
                interval = 2,
                byDay = days(MONDAY, WEDNESDAY, FRIDAY),
                firstDayOfWeek = SUNDAY,
                until = at("1997-12-23T19:00:00"),
            )
        val september = listOf("01", "03", "05", "15", "17", "19", "29").map { "1997-09-$it" }
        val october = listOf("01", "03", "13", "15", "17", "27", "29", "31").map { "1997-10-$it" }
        val november = listOf("10", "12", "14", "24", "26", "28").map { "1997-11-$it" }
        val december = listOf("08", "10", "12", "22").map { "1997-12-$it" }
        assertEquals(september + october + november + december, dates(rule, start = "1997-09-01"))
    }

    @Test
    fun everyOtherWeekOnTuesdayAndThursdayForEight() =
        assertEquals(
            listOf("09-02", "09-04", "09-16", "09-18", "09-30", "10-02", "10-14", "10-16").map { "1997-$it" },
            dates(
                RecurrenceRule(
                    Frequency.Weekly,
                    interval = 2,
                    count = 8,
                    byDay = days(TUESDAY, THURSDAY),
                    firstDayOfWeek = SUNDAY,
                ),
            ),
        )

    @Test
    fun theWeekStartChangesWhichWeeksAnIntervalPicks() {
        val rule = RecurrenceRule(Frequency.Weekly, interval = 2, count = 4, byDay = days(TUESDAY, SUNDAY))
        assertEquals(
            listOf("1997-08-05", "1997-08-10", "1997-08-19", "1997-08-24"),
            dates(rule, start = "1997-08-05"),
        )
        assertEquals(
            listOf("1997-08-05", "1997-08-17", "1997-08-19", "1997-08-31"),
            dates(rule.copy(firstDayOfWeek = SUNDAY), start = "1997-08-05"),
        )
    }

    @Test
    fun aRuleWithinADayGivesItsFirstOccurrence() {
        listOf(Frequency.Hourly, Frequency.Minutely, Frequency.Secondly).forEach { frequency ->
            assertEquals(listOf("1997-09-02"), dates(RecurrenceRule(frequency, interval = 3, count = 6)))
        }
    }
}
