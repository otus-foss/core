package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.THURSDAY
import kotlinx.datetime.DayOfWeek.TUESDAY
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTimedValue

class ExpansionSpeedTest {
    private val rules =
        listOf(
            RecurrenceRule(Frequency.Daily),
            RecurrenceRule(Frequency.Daily, count = 100_000),
            RecurrenceRule(Frequency.Weekly, byDay = days(MONDAY, THURSDAY)),
            RecurrenceRule(Frequency.Weekly, interval = 2, count = 5_000),
            RecurrenceRule(Frequency.Monthly, byDay = listOf(NDay(TUESDAY, 2))),
            RecurrenceRule(Frequency.Yearly),
        )

    private fun calendar(start: String): List<CalendarEvent> =
        List(SERIES) {
            series(start, rules[it % rules.size], """{"timeZone": "Asia/Tokyo"}""")
        }

    // The limits are far above what a jump takes and far below what a walk takes, so machines can differ.
    private fun assertQuick(events: List<CalendarEvent>) {
        val (found, took) = measureTimedValue { events.sumOf { it.found("2026-10-26", "2026-12-06").size } }
        println("$found occurrences of ${events.size} series in $took")
        assertTrue(found > events.size)
        assertTrue(took < LIMIT, "$took")
    }

    @Test
    fun aMonthOfManyOldSeriesIsQuick() = assertQuick(calendar("1996-10-14T09:00:00"))

    // Walking here from the year 1 takes minutes.
    @Test
    fun aSeriesIsNotWalkedFromItsStart() = assertQuick(calendar("0001-01-01T09:00:00"))
}

private const val SERIES = 500
private val LIMIT = 5.seconds
