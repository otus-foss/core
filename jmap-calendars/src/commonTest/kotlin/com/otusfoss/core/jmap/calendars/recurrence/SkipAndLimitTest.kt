package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.DayOfWeek.FRIDAY
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.SUNDAY
import kotlinx.datetime.DayOfWeek.TUESDAY
import kotlin.test.Test
import kotlin.test.assertEquals

class SkipAndLimitTest {
    private fun dates(
        start: String,
        rule: RecurrenceRule,
        from: String = "2024-01-01",
        to: String = "2032-12-31",
    ) = series("${start}T09:00:00", rule).dates(from, to)

    @Test
    fun theTwentyNinthOfFebruaryFollowsSkip() {
        val yearly = RecurrenceRule(Frequency.Yearly, count = 5)
        assertEquals(listOf("2024-02-29", "2028-02-29", "2032-02-29"), dates("2024-02-29", yearly))
        assertEquals(
            listOf("2024-02-29", "2025-02-28", "2026-02-28", "2027-02-28", "2028-02-29"),
            dates("2024-02-29", yearly.copy(skip = Skip.Backward)),
        )
        assertEquals(
            listOf("2024-02-29", "2025-03-01", "2026-03-01", "2027-03-01", "2028-02-29"),
            dates("2024-02-29", yearly.copy(skip = Skip.Forward)),
        )
    }

    @Test
    fun theThirtyFirstFollowsSkipInShortMonths() {
        val monthly = RecurrenceRule(Frequency.Monthly, count = 5)
        assertEquals(
            listOf("2026-01-31", "2026-03-31", "2026-05-31", "2026-07-31", "2026-08-31"),
            dates("2026-01-31", monthly),
        )
        assertEquals(
            listOf("2026-01-31", "2026-02-28", "2026-03-31", "2026-04-30", "2026-05-31"),
            dates("2026-01-31", monthly.copy(skip = Skip.Backward)),
        )
        assertEquals(
            listOf("2026-01-31", "2026-03-01", "2026-03-31", "2026-05-01", "2026-05-31"),
            dates("2026-01-31", monthly.copy(skip = Skip.Forward)),
        )
    }

    // Skip can give one date twice: a moved day and the day the next period asks for.
    @Test
    fun aDateThatSkipMakesTwiceIsCountedOnce() {
        val rule =
            RecurrenceRule(Frequency.Monthly, byMonthDay = listOf(1, 31), skip = Skip.Forward, count = 6)
        assertEquals(
            listOf("2026-01-31", "2026-02-01", "2026-03-01", "2026-03-31", "2026-04-01", "2026-05-01"),
            dates("2026-01-31", rule),
        )
    }

    @Test
    fun aDayBeforeTheFirstFollowsSkipToo() {
        val rule = RecurrenceRule(Frequency.Monthly, byMonthDay = listOf(-31), count = 4)
        assertEquals(listOf("2026-03-01", "2026-05-01", "2026-07-01", "2026-08-01"), dates("2026-03-01", rule))
        assertEquals(
            listOf("2026-03-01", "2026-03-31", "2026-05-01", "2026-05-31"),
            dates("2026-03-01", rule.copy(skip = Skip.Backward)),
        )
    }

    @Test
    fun theLastFridayAndTheSecondTuesday() {
        val last = RecurrenceRule(Frequency.Monthly, byDay = listOf(NDay(FRIDAY, -1)), count = 4)
        assertEquals(listOf("2026-10-30", "2026-11-27", "2026-12-25", "2027-01-29"), dates("2026-10-30", last))
        val second = RecurrenceRule(Frequency.Monthly, byDay = listOf(NDay(TUESDAY, 2)), count = 4)
        assertEquals(listOf("2026-10-13", "2026-11-10", "2026-12-08", "2027-01-12"), dates("2026-10-13", second))
    }

    @Test
    fun anIntervalOfTwoWeeksWithEitherWeekStart() {
        val rule = RecurrenceRule(Frequency.Weekly, interval = 2, byDay = days(SUNDAY, MONDAY), count = 5)
        assertEquals(
            listOf("2026-10-05", "2026-10-11", "2026-10-19", "2026-10-25", "2026-11-02"),
            dates("2026-10-05", rule),
        )
        assertEquals(
            listOf("2026-10-05", "2026-10-18", "2026-10-19", "2026-11-01", "2026-11-02"),
            dates("2026-10-05", rule.copy(firstDayOfWeek = SUNDAY)),
        )
    }

    @Test
    fun untilIncludesTheOccurrenceAtThatVeryTime() {
        val exact = RecurrenceRule(Frequency.Daily, until = at("2026-10-16T09:00:00"))
        assertEquals(listOf("2026-10-14", "2026-10-15", "2026-10-16"), dates("2026-10-14", exact))
        val before = exact.copy(until = at("2026-10-16T08:59:59"))
        assertEquals(listOf("2026-10-14", "2026-10-15"), dates("2026-10-14", before))
        val midnight = exact.copy(until = at("2026-10-16T00:00:00"))
        assertEquals(listOf("2026-10-14", "2026-10-15"), dates("2026-10-14", midnight))
    }

    @Test
    fun untilOfAWholeDaySeriesIncludesItsDay() {
        val rule = RecurrenceRule(Frequency.Daily, until = at("2026-10-15T00:00:00"))
        val days = series("2026-10-14T00:00:00", rule, """{"showWithoutTime": true, "duration": "P1D"}""")
        assertEquals(listOf("2026-10-14", "2026-10-15"), days.dates("2026-10-01", "2026-10-31"))
    }

    @Test
    fun theStartCountsEvenWhenTheRuleWouldNotGiveIt() {
        val rule = RecurrenceRule(Frequency.Weekly, byDay = days(FRIDAY), count = 3)
        assertEquals(listOf("2026-10-14", "2026-10-16", "2026-10-23"), dates("2026-10-14", rule))
        val ended = RecurrenceRule(Frequency.Daily, until = at("2026-10-01T00:00:00"))
        assertEquals(listOf("2026-10-14"), dates("2026-10-14", ended))
    }

    @Test
    fun aCountRunsOutAcrossRanges() {
        val daily = RecurrenceRule(Frequency.Daily, count = 400)
        // The 400th day from 1 January 2026 is 4 February 2027.
        assertEquals(listOf("2027-02-03", "2027-02-04"), dates("2026-01-01", daily, "2027-02-03", "2027-02-10"))
        val weekly = RecurrenceRule(Frequency.Weekly, byDay = days(MONDAY, FRIDAY), count = 7)
        // Seven are 14 October itself, then Friday 16, 19, 23, 26, 30 October, and 2 November.
        assertEquals(listOf("2026-11-02"), dates("2026-10-14", weekly, "2026-11-01", "2026-11-30"))
    }

    @Test
    fun aRuleThatNeverMatchesGivesOnlyTheStart() {
        val never = RecurrenceRule(Frequency.Monthly, byMonth = listOf(2), byMonthDay = listOf(30), count = 3)
        assertEquals(listOf("2026-01-15"), dates("2026-01-15", never))
    }

    @Test
    fun aLimitKeepsOnlyMatchingDays() {
        val weekdays = RecurrenceRule(Frequency.Daily, byMonth = listOf(10), byMonthDay = listOf(1, -1))
        assertEquals(
            listOf("2026-10-14", "2026-10-31", "2027-10-01", "2027-10-31"),
            dates("2026-10-14", weekdays, to = "2027-12-31"),
        )
        val leap = RecurrenceRule(Frequency.Yearly, byYearDay = listOf(366), count = 3)
        assertEquals(listOf("2024-12-31", "2028-12-31", "2032-12-31"), dates("2024-12-31", leap))
    }
}
