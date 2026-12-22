package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.text
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** A new start for all events, set on an occurrence that does not read like the series. */
class MovedStartTest {
    private val newYork = TimeZone.of("America/New_York")
    private val weekly = RecurrenceRule(Frequency.Weekly)

    // Wednesdays at 9:00 from 14 October 2026.
    private fun standup(more: String) = series("2026-10-14T09:00:00", weekly, more)

    private val inNewYork =
        """
        {"timeZone": "Europe/Zurich", "recurrenceOverrides":
         {"2026-10-21T09:00:00": {"start": "2026-10-21T10:00:00", "timeZone": "America/New_York"}}}
        """

    private val wholeDay =
        """
        {"timeZone": "Europe/Zurich", "recurrenceOverrides": {"2026-10-21T09:00:00":
         {"start": "2026-10-21T00:00:00", "showWithoutTime": true, "duration": "P1D", "timeZone": null}}}
        """

    @Test
    fun theZoneOfTheEditedOccurrenceComesWithItsTime() {
        val event = standup(inNewYork)
        val moved = event.allOccurrences("2026-10-21T09:00:00", """{"start": "2026-10-21T11:00:00"}""")
        assertEquals("America/New_York", moved.json.text("timeZone"))
        assertEquals(
            listOf("2026-10-14T11:00 Standup", "2026-10-21T11:00 Standup", "2026-10-28T11:00 Standup"),
            moved.titled("2026-10-14", "2026-10-28", newYork),
        )
    }

    @Test
    fun movingAWholeDayOccurrenceMakesEveryEventWholeDay() {
        val event = standup(wholeDay)
        val moved = event.allOccurrences("2026-10-21T09:00:00", """{"start": "2026-10-22T00:00:00"}""")
        assertNull(moved.json.text("timeZone"))
        assertEquals("P1D", moved.json.text("duration"))
        assertEquals(
            listOf("2026-10-15T00:00 2026-10-16T00:00", "2026-10-22T00:00 2026-10-23T00:00"),
            moved.found("2026-10-15", "2026-10-22").map { "${it.start} ${it.end}" },
        )
    }

    @Test
    fun theFollowingEventsReadAsTheEditedOne() {
        val changes = json("""{"start": "2026-10-21T11:00:00"}""")
        val split = standup(inNewYork).splitAt(at("2026-10-21T09:00:00"), changes, "u2")
        assertEquals(
            listOf("2026-10-21T11:00 Standup", "2026-10-28T11:00 Standup"),
            checkNotNull(split.following).titled("2026-10-21", "2026-10-28", newYork),
        )
    }

    @Test
    fun aValueSetWithTheNewStartWinsOverTheOccurrencesOwn() {
        val changes = """{"start": "2026-10-21T11:00:00", "timeZone": "Europe/London"}"""
        val moved = standup(inNewYork).allOccurrences("2026-10-21T09:00:00", changes)
        assertEquals("Europe/London", moved.json.text("timeZone"))
    }

    private val added = """{"recurrenceOverrides": {"2026-10-23T15:00:00": {"title": "Extra"}}}"""

    @Test
    fun anEditedAddedDateMovesWithTheRest() {
        val moved = standup(added).allOccurrences("2026-10-23T15:00:00", """{"start": "2026-10-23T16:00:00"}""")
        assertEquals(
            listOf("2026-10-21T16:00 Standup", "2026-10-23T16:00 Extra", "2026-10-28T16:00 Standup"),
            moved.titled("2026-10-21", "2026-10-28"),
        )
    }

    @Test
    fun anEditedAddedDateStartsTheFollowingEvents() {
        val changes = json("""{"start": "2026-10-23T16:00:00"}""")
        val event = standup(added)
        val split = event.splitAt(at("2026-10-23T15:00:00"), changes, "u2")
        assertEquals(
            listOf("2026-10-23T16:00 Extra", "2026-10-28T16:00 Standup"),
            checkNotNull(split.following).titled("2026-10-21", "2026-10-28"),
        )
        assertEquals(
            listOf("2026-10-14T09:00 Standup", "2026-10-21T09:00 Standup"),
            event.applying(split.patch).titled("2026-10-01", "2026-12-31"),
        )
    }

    @Test
    fun anAddedDateThatWasMovedStaysWhereItIsPutNow() {
        val movedBefore =
            """{"recurrenceOverrides": {"2026-10-23T15:00:00": {"title": "Extra", "start": "2026-10-24T15:00:00"}}}"""
        val changes = """{"start": "2026-10-25T16:00:00"}"""
        val moved = standup(movedBefore).allOccurrences("2026-10-23T15:00:00", changes)
        val extra = moved.titled("2026-10-01", "2026-11-05").filter { it.endsWith("Extra") }
        assertEquals(listOf("2026-10-25T16:00 Extra"), extra)
    }
}
