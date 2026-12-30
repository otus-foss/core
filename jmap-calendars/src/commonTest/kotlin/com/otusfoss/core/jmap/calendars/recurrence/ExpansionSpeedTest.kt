package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.THURSDAY
import kotlinx.datetime.DayOfWeek.TUESDAY
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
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

    // Wednesdays since 2007, each moved an hour by hand, of an event with as much on it as a synced one.
    private fun movedEveryWeek(): CalendarEvent {
        val first = LocalDate.parse("2007-10-03")
        val overrides =
            (0 until MOVED).joinToString { week ->
                val date = first.plusDays(week * DAYS_IN_WEEK)
                """"${date}T09:00:00": {"start": "${date}T10:00:00", "title": "Moved",
                    "participants/p1/participationStatus": "accepted"}"""
            }
        val people =
            (1..20).joinToString { """"p$it": {"calendarAddress": "mailto:alex$it@cal.test", "name": "Alex $it"}""" }
        val synced = (1..20).joinToString { """"example.com:property$it": true""" }
        val more =
            """{"timeZone": "Europe/Zurich", "participants": {$people}, $synced, "recurrenceOverrides": {$overrides}}"""
        return series("${first}T09:00:00", RecurrenceRule(Frequency.Weekly), more)
    }

    // Both times come from the same run, so a slow machine or coverage slows them alike.
    @Test
    fun manyMovedOccurrencesAreOnlyBuiltWhenTheyShow() {
        val event = movedEveryWeek()
        val (all, whole) = measureTimedValue { (1..ROUNDS).sumOf { event.found("2007-10-01", "2026-12-31").size } }
        val (found, page) = measureTimedValue { (1..ROUNDS).sumOf { event.found("2026-10-26", "2026-11-08").size } }
        println("$ROUNDS times the whole series in $whole, one page of it in $page")
        assertTrue(all >= ROUNDS * MOVED, "$all")
        assertEquals(ROUNDS * 2, found)
        assertTrue(page * MUCH_FASTER < whole, "$page against $whole")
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
private const val MOVED = 1_000
private const val ROUNDS = 30
private const val MUCH_FASTER = 3
private val LIMIT = 5.seconds
