package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OverrideTest {
    // Wednesdays at 9:00 from 14 October 2026.
    private fun standup(overrides: String) =
        series(
            "2026-10-14T09:00:00",
            RecurrenceRule(Frequency.Weekly),
            """{"recurrenceOverrides": $overrides, "locations": {"1": {"name": "Studio"}}}""",
        )

    private fun CalendarEvent.titles(
        from: String = "2026-10-14",
        to: String = "2026-10-28",
    ) = found(from, to).map { "${it.start} ${it.event.title}" }

    @Test
    fun anOverridePatchesItsOccurrenceAlone() {
        val event = standup("""{"2026-10-21T09:00:00": {"title": "Retro", "locations/1/name": "Cafe"}}""")
        assertEquals(
            listOf("2026-10-14T09:00 Standup", "2026-10-21T09:00 Retro", "2026-10-28T09:00 Standup"),
            event.titles(),
        )
        assertEquals(listOf("Studio", "Cafe", "Studio"), event.found("2026-10-14", "2026-10-28").map { it.event.place })
    }

    @Test
    fun anOverrideThatSetsAPathAndAPartOfItIsIgnoredWhole() {
        val both = """"title": "Retro", "locations/1": {"name": "Cafe"}, "locations/1/name": "Roof""""
        val event = standup("""{"2026-10-21T09:00:00": {$both}}""")

        val second = event.found("2026-10-21", "2026-10-21").single().event

        assertEquals("Standup Studio", "${second.title} ${second.place}")
    }

    @Test
    fun anOccurrenceMovedOutOfTheRangeIsGoneFromIt() {
        val event = standup("""{"2026-10-21T09:00:00": {"start": "2026-11-05T09:00:00"}}""")
        assertTrue(event.titles("2026-10-19", "2026-10-25").isEmpty())
        assertEquals(listOf("2026-11-05T09:00 Standup"), event.titles("2026-11-05", "2026-11-05"))
    }

    @Test
    fun anOccurrenceMovedIntoTheRangeIsThere() {
        val event = standup("""{"2027-06-30T09:00:00": {"start": "2026-10-16T12:00:00", "duration": "PT2H"}}""")
        val found = event.found("2026-10-16", "2026-10-16").single()
        assertEquals("2026-10-16T12:00 2026-10-16T14:00", "${found.start} ${found.end}")
        assertEquals(at("2027-06-30T09:00:00"), found.recurrenceId)
        assertTrue(event.titles("2027-06-30", "2027-06-30").isEmpty())
    }

    @Test
    fun aLongerOccurrenceReachesARangeItsSeriesWouldNot() {
        val event = standup("""{"2026-10-21T09:00:00": {"duration": "P3D"}}""")
        assertEquals(listOf("2026-10-21T09:00 Standup"), event.titles("2026-10-24", "2026-10-24"))
    }

    @Test
    fun theFirstOccurrenceCanBeExcluded() {
        val event = standup("""{"2026-10-14T09:00:00": {"excluded": true}}""")
        assertEquals(listOf("2026-10-21T09:00 Standup", "2026-10-28T09:00 Standup"), event.titles())
    }

    @Test
    fun anOverrideOfADateTheRuleDoesNotGiveAddsIt() {
        val event = standup("""{"2026-10-16T15:00:00": {"title": "Extra"}, "2026-10-09T09:00:00": {}}""")
        assertEquals(
            listOf("2026-10-09T09:00 Standup", "2026-10-14T09:00 Standup", "2026-10-16T15:00 Extra"),
            event.titles("2026-10-01", "2026-10-20"),
        )
    }

    @Test
    fun addedDatesWorkWithoutARule() {
        val event =
            series("2026-10-14T09:00:00", null, """{"recurrenceOverrides": {"2026-11-02T10:00:00": {}}}""")
        assertEquals(listOf("2026-10-14", "2026-11-02"), event.dates("2026-10-01", "2026-12-01"))
        assertTrue(event.isRecurring)
    }

    @Test
    fun anExcludedDateTheRuleDoesNotGiveAddsNothing() {
        val event = standup("""{"2026-10-16T09:00:00": {"excluded": true}}""")
        assertEquals(3, event.titles().size)
    }

    // RFC 8620 applies a patch object as a whole or not at all; the ignored paths are JSCalendar's.
    @Test
    fun aPatchThatDoesNotFitIsLeftOutWhole() {
        val event = standup("""{"2026-10-21T09:00:00": {"title": "Retro", "locations/2/name": "Cafe"}}""")
        assertEquals("2026-10-21T09:00 Standup", event.titles()[1])
        val ignored = standup("""{"2026-10-21T09:00:00": {"title": "Retro", "uid": "other", "calendarIds/x": true}}""")
        val occurrence = ignored.found("2026-10-21", "2026-10-21").single().event
        assertEquals("Retro" to "u1", occurrence.title to occurrence.uid)
        assertTrue(occurrence.calendarIds.isEmpty())
    }

    @Test
    fun anOccurrenceKeepsEveryPropertyTheModuleDoesNotKnow() {
        val event = series("2026-10-14T09:00:00", RecurrenceRule(Frequency.Daily), """{"example.com:x": [1]}""")
        assertEquals(
            event.json["example.com:x"],
            event
                .found("2026-10-15", "2026-10-15")
                .single()
                .event.json["example.com:x"],
        )
    }

    @Test
    fun aRuleThatDoesNotReadShowsTheFirstOccurrenceAndTheOverrides() {
        val rule = """{"frequency": "daily", "byHour": [9, 17]}"""
        val event =
            event(
                """
                {"start": "2026-10-14T09:00:00", "recurrenceRule": $rule,
                 "recurrenceOverrides": {"2026-10-15T17:00:00": {}}}
                """,
            )
        assertEquals(listOf("2026-10-14", "2026-10-15"), event.dates("2026-10-01", "2026-10-31"))
        assertTrue(event.isRecurring)
        assertEquals(null, event.recurrence)
    }
}
