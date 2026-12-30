package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Moving a series to a time at which one of its days has an added meeting. */
class SharedDateTest {
    private val weekly = RecurrenceRule(Frequency.Weekly)
    private val toTen = """{"start": "2026-10-14T10:00:00"}"""

    // Wednesdays at 9:00 from 7 October 2026, and another meeting at 10:00 on the 21st.
    private fun standup(regular: String = "") =
        series(
            "2026-10-07T09:00:00",
            weekly,
            """
            {"recurrenceOverrides": {$regular
             "2026-10-21T10:00:00": {"title": "Hiring", "description": "Two people"}}}
            """,
        )

    private fun CalendarEvent.later() = allOccurrences("2026-10-14T09:00:00", toTen)

    @Test
    fun twoMeetingsNeverBecomeOne() {
        val event = standup(""""2026-10-21T09:00:00": {"title": "Budget", "description": "Bring numbers"},""")
        assertFailsWith<IllegalArgumentException> { event.later() }
        assertFailsWith<IllegalArgumentException> { event.splitAt(at("2026-10-14T09:00:00"), json(toTen), "u2") }
    }

    @Test
    fun aMeetingWithoutChangesOfItsOwnIsNotLostEither() {
        assertFailsWith<IllegalArgumentException> { standup().later() }
    }

    @Test
    fun anAddedMeetingCannotMoveOntoADateOfTheRule() {
        val changes = """{"start": "2026-10-21T11:00:00"}"""
        assertFailsWith<IllegalArgumentException> { standup().allOccurrences("2026-10-21T10:00:00", changes) }
    }

    @Test
    fun aDeletedMeetingLeavesItsPlaceToTheAddedOne() {
        val expected = listOf("2026-10-07T10:00 Standup", "2026-10-14T10:00 Standup", "2026-10-21T10:00 Hiring")
        val before = standup(""""2026-10-21T09:00:00": {"excluded": true},""")
        assertEquals(expected, before.later().titled("2026-10-01", "2026-10-21"))
        val after = """{"recurrenceOverrides": {"2026-10-21T10:00:00": {"title": "Hiring"},
            "2026-10-21T09:00:00": {"excluded": true}}}"""
        val event = series("2026-10-07T09:00:00", weekly, after)
        assertEquals(expected, event.later().titled("2026-10-01", "2026-10-21"))
    }

    @Test
    fun aChangeThatMovesNothingKeepsBoth() {
        val renamed = standup().allOccurrences("2026-10-14T09:00:00", """{"title": "Sync"}""")
        assertEquals(
            listOf("2026-10-21T09:00 Sync", "2026-10-21T10:00 Sync"),
            renamed.titled("2026-10-21", "2026-10-21"),
        )
    }
}
