package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.text
import kotlinx.datetime.DayOfWeek.FRIDAY
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.SUNDAY
import kotlinx.datetime.DayOfWeek.THURSDAY
import kotlinx.datetime.DayOfWeek.TUESDAY
import kotlinx.datetime.DayOfWeek.WEDNESDAY
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PatchedSeriesTest {
    private val third = at("2026-10-28T09:00:00")
    private val weekly = RecurrenceRule(Frequency.Weekly)

    private val overrides =
        """
        {"recurrenceOverrides": {"2026-10-21T09:00:00": {"title": "Retro", "start": "2026-10-21T11:00:00"},
         "2026-11-04T09:00:00": {"excluded": true}, "2026-11-13T17:00:00": {"title": "Extra"}}}
        """

    // Wednesdays at 9:00 from 14 October 2026.
    private fun standup(
        rule: RecurrenceRule = weekly,
        more: String = "{}",
    ) = series("2026-10-14T09:00:00", rule, more)

    private fun CalendarEvent.changed(
        changes: String,
        id: String = "2026-10-28T09:00:00",
    ) = applying(patchedSeries(at(id), json(changes)))

    private fun CalendarEvent.shown(to: String = "2026-11-18") =
        found("2026-10-01", to).map { "${it.start} ${it.event.title}" }

    @Test
    fun aChangedValueReachesEveryOccurrenceAndKeepsTheRest() {
        val renamed = standup(more = overrides).changed("""{"title": "Sync"}""")
        assertEquals(
            listOf(
                "2026-10-14T09:00 Sync",
                "2026-10-21T11:00 Sync",
                "2026-10-28T09:00 Sync",
                "2026-11-11T09:00 Sync",
                "2026-11-13T17:00 Sync",
                "2026-11-18T09:00 Sync",
            ),
            renamed.shown(),
        )
    }

    @Test
    fun aNewTimeMovesTheSeriesAndItsOverrides() {
        val later = standup(more = overrides).changed("""{"start": "2026-10-28T10:30:00"}""")
        assertEquals("2026-10-14T10:30:00", later.json.text("start"))
        assertEquals(
            listOf(
                "2026-10-14T10:30 Standup",
                "2026-10-21T10:30 Retro",
                "2026-10-28T10:30 Standup",
                "2026-11-11T10:30 Standup",
                "2026-11-13T17:00 Extra",
                "2026-11-18T10:30 Standup",
            ),
            later.shown(),
        )
    }

    @Test
    fun anUnchangedStartMovesNothing() {
        val patch = standup(more = overrides).patchedSeries(third, json("""{"start": "2026-10-28T09:00:00"}"""))
        assertEquals(json("{}"), patch)
    }

    @Test
    fun aNewDayTurnsAWeeklyRuleWithIt() {
        val rule = weekly.copy(byDay = days(MONDAY, WEDNESDAY), count = 4)
        val moved = standup(rule).changed("""{"start": "2026-10-22T09:00:00"}""", "2026-10-21T09:00:00")
        assertEquals(days(TUESDAY, THURSDAY), moved.recurrence?.byDay)
        assertEquals(
            listOf("2026-10-15", "2026-10-20", "2026-10-22", "2026-10-27"),
            moved.dates("2026-10-01", "2027-01-01"),
        )
    }

    @Test
    fun aMoveAcrossTheWeekStartKeepsTheWeeksOfALongerInterval() {
        val rule = weekly.copy(interval = 2, byDay = days(SUNDAY, MONDAY), count = 6)
        val event = series("2026-10-12T09:00:00", rule)
        val before = event.dates("2026-10-01", "2027-01-01")
        val moved = event.changed("""{"start": "2026-10-13T09:00:00"}""", "2026-10-12T09:00:00")
        assertEquals(
            before.map {
                kotlinx.datetime.LocalDate
                    .parse(it)
                    .plusDays(1)
                    .toString()
            },
            moved.dates("2026-10-01", "2027-01-01"),
        )
    }

    @Test
    fun aNewDayTurnsTheWeekdaysOfADailyRule() {
        val rule = RecurrenceRule(Frequency.Daily, byDay = days(WEDNESDAY, FRIDAY), count = 3)
        val moved = standup(rule).changed("""{"start": "2026-10-15T09:00:00"}""", "2026-10-14T09:00:00")
        assertEquals(listOf("2026-10-15", "2026-10-17", "2026-10-22"), moved.dates("2026-10-01", "2026-12-01"))
    }

    @Test
    fun aMonthlyRuleTakesTheNewDayOrWeekday() {
        val day = series("2026-10-14T09:00:00", RecurrenceRule(Frequency.Monthly, byMonthDay = listOf(14), count = 3))
        val later = day.changed("""{"start": "2026-11-20T09:00:00"}""", "2026-11-14T09:00:00")
        assertEquals(listOf(20), later.recurrence?.byMonthDay)
        assertEquals(listOf("2026-10-20", "2026-11-20", "2026-12-20"), later.dates("2026-10-01", "2027-06-01"))

        val nth = RecurrenceRule(Frequency.Monthly, byDay = listOf(NDay(WEDNESDAY, 2)), count = 3)
        val tuesday = standup(nth).changed("""{"start": "2026-10-13T09:00:00"}""", "2026-10-14T09:00:00")
        assertEquals(listOf(NDay(TUESDAY, 2)), tuesday.recurrence?.byDay)
        assertEquals(listOf("2026-10-13", "2026-11-10", "2026-12-08"), tuesday.dates("2026-10-01", "2027-06-01"))
    }

    @Test
    fun theFifthWeekdayBecomesTheLast() {
        val nth = RecurrenceRule(Frequency.Monthly, byDay = listOf(NDay(WEDNESDAY, 2)))
        val moved = standup(nth).changed("""{"start": "2026-10-29T09:00:00"}""", "2026-10-14T09:00:00")
        assertEquals(listOf(NDay(THURSDAY, -1)), moved.recurrence?.byDay)
    }

    @Test
    fun aYearlyRuleTakesTheNewDate() {
        val rule = RecurrenceRule(Frequency.Yearly, byMonth = listOf(10), byMonthDay = listOf(14))
        val moved = standup(rule).changed("""{"start": "2027-11-02T09:00:00"}""", "2027-10-14T09:00:00")
        assertEquals(listOf(11) to listOf(2), moved.recurrence?.byMonth to moved.recurrence?.byMonthDay)
        assertEquals(listOf("2026-11-02", "2027-11-02"), moved.dates("2026-01-01", "2027-12-31"))
    }

    @Test
    fun aRuleWhoseDaysCannotMoveKeepsThem() {
        val lastWorkday =
            RecurrenceRule(
                Frequency.Monthly,
                byDay = days(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY),
                bySetPosition = listOf(-1),
            )
        val event =
            series("2026-10-30T09:00:00", lastWorkday, """{"recurrenceOverrides": {"2026-11-30T09:00:00": {}}}""")
        val moved = event.changed("""{"start": "2026-10-29T08:00:00"}""", "2026-10-30T09:00:00")
        assertEquals(lastWorkday, moved.recurrence)
        assertEquals("2026-10-30T08:00:00", moved.json.text("start"))
        assertEquals(listOf("2026-10-30", "2026-11-30"), moved.dates("2026-10-01", "2026-11-30"))
        assertEquals(setOf("2026-11-30T08:00:00"), (moved.json["recurrenceOverrides"] as Map<*, *>).keys)
    }

    @Test
    fun anEndMovesWithTheSeriesSoItKeepsEveryOccurrence() {
        val bounded = standup(weekly.copy(until = at("2026-11-04T09:00:00")))
        val later = bounded.changed("""{"start": "2026-10-29T18:00:00"}""")
        assertEquals(at("2026-11-05T18:00:00"), later.recurrence?.until)
        assertEquals(
            listOf("2026-10-15", "2026-10-22", "2026-10-29", "2026-11-05"),
            later.dates("2026-10-01", "2027-01-01"),
        )
    }

    @Test
    fun aNewRuleDropsTheOverridesOfDatesItNoLongerGives() {
        val fortnightly = weekly.copy(interval = 2)
        val edited = standup(more = overrides).changed("""{"recurrenceRule": ${fortnightly.toJson()}}""")
        assertEquals(
            listOf(
                "2026-10-14T09:00 Standup",
                "2026-10-28T09:00 Standup",
                "2026-11-11T09:00 Standup",
                "2026-11-13T17:00 Extra",
            ),
            edited.shown("2026-11-18"),
        )
    }

    @Test
    fun aNewRuleKeepsTheOverridesOfDatesItStillGives() {
        val daily = RecurrenceRule(Frequency.Daily)
        val edited = standup(more = overrides).changed("""{"recurrenceRule": ${daily.toJson()}}""")
        val dates = edited.dates("2026-10-21", "2026-11-05")
        assertEquals("2026-10-21T11:00 Retro", edited.shown()[7])
        assertEquals(false, "2026-11-04" in dates)
    }

    @Test
    fun endingTheRepeatingLeavesOneEventAtTheStart() {
        val once = standup(more = overrides).changed("""{"recurrenceRule": null, "title": "Once"}""")
        assertNull(once.json["recurrenceRule"])
        assertNull(once.json["recurrenceOverrides"])
        assertEquals(listOf("2026-10-14T09:00 Once"), once.shown())
    }

    @Test
    fun makingASeriesWholeDayMovesItsOverridesToMidnight() {
        val changes = """{"start": "2026-10-28T00:00:00", "duration": "P1D", "showWithoutTime": true}"""
        val days = standup(weekly.copy(until = at("2026-11-18T09:00:00")), overrides).changed(changes)
        assertEquals(at("2026-11-18T00:00:00"), days.recurrence?.until)
        assertEquals(
            listOf("2026-10-14", "2026-10-21", "2026-10-28", "2026-11-11", "2026-11-13", "2026-11-18"),
            days.dates("2026-10-01", "2026-12-31"),
        )
    }

    @Test
    fun aChangeThatOnlyAnOverrideCanTakeSetsTheWholeProperty() {
        val event = standup(more = """{"recurrenceOverrides": {"2026-10-28T09:00:00": {"locations": {"1": {}}}}}""")
        val patch = event.patchedSeries(third, json("""{"locations/1/name": "Roof"}"""))
        assertEquals(json("""{"1": {"name": "Roof"}}"""), patch["locations"])
        assertEquals(
            "Roof",
            event
                .applying(patch)
                .found("2026-10-14", "2026-10-14")
                .single()
                .event.place,
        )
    }
}
