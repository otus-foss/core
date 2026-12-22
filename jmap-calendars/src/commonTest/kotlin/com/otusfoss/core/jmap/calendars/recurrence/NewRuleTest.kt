package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.text
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.WEDNESDAY
import kotlin.test.Test
import kotlin.test.assertEquals

/** A new rule for all events, chosen on an occurrence far from the start of the series. */
class NewRuleTest {
    private val overrides =
        """
        {"recurrenceOverrides": {"2026-01-05T09:00:00": {"title": "Kickoff"},
         "2026-10-14T09:00:00": {"title": "Retro"}}}
        """

    // Mondays and Wednesdays from Monday 5 January 2026.
    private val event =
        series("2026-01-05T09:00:00", RecurrenceRule(Frequency.Weekly, byDay = days(MONDAY, WEDNESDAY)), overrides)

    private fun chosen(
        rule: RecurrenceRule,
        id: String = "2026-10-14T09:00:00",
    ): CalendarEvent = event.allOccurrences(id, """{"recurrenceRule": ${rule.toJson()}}""")

    @Test
    fun aNewRuleTakesWhatItLeavesOpenFromTheEditedDate() {
        val monthly = chosen(RecurrenceRule(Frequency.Monthly))
        assertEquals("2026-01-14T09:00:00", monthly.json.text("start"))
        assertEquals(RecurrenceRule(Frequency.Monthly), monthly.recurrence)
        assertEquals(listOf("2026-10-14T09:00 Retro"), monthly.titled("2026-10-01", "2026-10-31"))
    }

    @Test
    fun theSeriesStartsOnTheFirstDateOfTheNewRule() {
        val wednesdays = chosen(RecurrenceRule(Frequency.Weekly, byDay = days(WEDNESDAY)))
        assertEquals("2026-01-07T09:00:00", wednesdays.json.text("start"))
        assertEquals(listOf("2026-01-07", "2026-01-14"), wednesdays.dates("2026-01-01", "2026-01-14"))
        assertEquals(setOf("2026-10-14T09:00:00"), wednesdays.overrideKeys())
    }

    @Test
    fun theStepsOfALongerIntervalGoThroughTheEditedDate() {
        val fortnightly = chosen(RecurrenceRule(Frequency.Weekly, interval = 2), "2026-10-21T09:00:00")
        assertEquals("2026-01-14T09:00:00", fortnightly.json.text("start"))
        assertEquals(listOf("2026-10-07", "2026-10-21"), fortnightly.dates("2026-10-01", "2026-10-31"))
    }

    @Test
    fun aNewRuleOnAMovedOccurrenceFollowsItsNewDay() {
        val changes =
            """{"start": "2026-10-15T09:00:00", "recurrenceRule": ${RecurrenceRule(Frequency.Monthly).toJson()}}"""
        val monthly = event.allOccurrences("2026-10-14T09:00:00", changes)
        assertEquals(listOf("2026-10-15"), monthly.dates("2026-10-01", "2026-10-31"))
        assertEquals("2026-01-15T09:00:00", monthly.json.text("start"))
    }

    // 31 January is the first such date, so nothing but the day of the edited date says it.
    @Test
    fun aDayThatTheNewStartCannotSayIsWrittenOut() {
        val rule = RecurrenceRule(Frequency.Monthly, skip = Skip.Backward)
        val end = series("2026-02-02T09:00:00", RecurrenceRule(Frequency.Daily))
        val monthly = end.allOccurrences("2026-03-31T09:00:00", """{"recurrenceRule": ${rule.toJson()}}""")
        assertEquals("2026-02-28T09:00:00", monthly.json.text("start"))
        assertEquals(listOf("2026-02-28", "2026-03-31", "2026-04-30"), monthly.dates("2026-02-01", "2026-04-30"))
    }
}
