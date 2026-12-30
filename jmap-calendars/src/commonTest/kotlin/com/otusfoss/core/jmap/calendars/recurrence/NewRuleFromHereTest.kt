package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.text
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** A new rule for this and the following events, chosen on an occurrence that was moved or added. */
class NewRuleFromHereTest {
    private val daily = RecurrenceRule(Frequency.Daily)
    private val rule = """"recurrenceRule": ${RecurrenceRule(Frequency.Weekly).toJson()}"""
    private val weekly = "{$rule}"

    // Every day at 9:00 from Thursday 1 October 2026. Wednesday the 14th moved to Thursday at noon.
    private fun moved(more: String = "") =
        series(
            "2026-10-01T09:00:00",
            daily,
            """
            {"recurrenceOverrides": {"2026-10-14T09:00:00":
              {"title": "Review", "start": "2026-10-15T12:00:00", "duration": "PT2H"} $more}}
            """,
        )

    private fun CalendarEvent.following(
        id: String,
        changes: String = weekly,
    ): CalendarEvent = checkNotNull(splitAt(at(id), json(changes), "u2").following)

    private fun CalendarEvent.shown(to: String = "2026-10-29") = titled("2026-10-01", to)

    @Test
    fun theSeriesRepeatsOnTheDayTheOccurrenceWasMovedTo() {
        val thursdays = moved().following("2026-10-14T09:00:00")
        assertEquals(
            listOf("2026-10-15T12:00 Review", "2026-10-22T12:00 Standup", "2026-10-29T12:00 Standup"),
            thursdays.shown(),
        )
        assertEquals("PT2H", thursdays.json.text("duration"))
    }

    @Test
    fun theOtherDatesKeepTheirExceptions() {
        val more =
            """
            , "2026-10-15T09:00:00": {"title": "Replaced"}, "2026-10-17T09:00:00": {"title": "Dropped"},
            "2026-10-21T09:00:00": {"excluded": true}, "2026-10-22T09:00:00": {"title": "Planning"},
            "2026-10-24T18:00:00": {"title": "Extra"}, "2026-10-29T09:00:00": {"excluded": true}
            """
        assertEquals(
            listOf("2026-10-15T12:00 Review", "2026-10-22T12:00 Planning", "2026-10-24T18:00 Extra"),
            moved(more).following("2026-10-14T09:00:00").shown(),
        )
    }

    // Noon in New York is 18:00 in Zurich, and 17:00 once the clocks went back in Zurich alone.
    @Test
    fun aMovedDateKeepsItsTimeWhenTheSeriesTakesAnotherZone() {
        val event =
            series(
                "2026-10-01T09:00:00",
                daily,
                """
                {"timeZone": "Europe/Zurich", "recurrenceOverrides": {
                 "2026-10-14T09:00:00": {"start": "2026-10-14T12:00:00", "timeZone": "America/New_York"},
                 "2026-10-21T09:00:00": {"start": "2026-10-22T11:00:00"}}}
                """,
            )
        assertEquals(
            listOf("2026-10-14T18:00 Standup", "2026-10-22T11:00 Standup", "2026-10-28T17:00 Standup"),
            event.following("2026-10-14T09:00:00").shown(),
        )
    }

    @Test
    fun aNewTimeSetWithTheRuleCountsFromTheMovedDay() {
        val more = """, "2026-10-22T09:00:00": {"excluded": true}"""
        val changes = """{"start": "2026-10-15T14:00:00", $rule}"""
        assertEquals(
            listOf("2026-10-15T14:00 Review", "2026-10-29T14:00 Standup"),
            moved(more).following("2026-10-14T09:00:00", changes).shown(),
        )
    }

    @Test
    fun theFirstOccurrenceKeepsItsNewTimeToo() {
        val event =
            series(
                "2026-10-14T09:00:00",
                daily,
                """{"recurrenceOverrides": {"2026-10-14T09:00:00": {"start": "2026-10-15T12:00:00"}}}""",
            )
        val split = event.splitAt(at("2026-10-14T09:00:00"), json(weekly), "u2")
        assertNull(split.following)
        assertEquals(
            listOf("2026-10-15T12:00 Standup", "2026-10-22T12:00 Standup"),
            event.applying(split.patch).shown("2026-10-22"),
        )
    }

    // Every day at 9:00 from Monday 4 January 2027, and once more at 15:00 on the 5th.
    private fun extra(
        rule: RecurrenceRule,
        more: String = "",
    ) = series(
        "2027-01-04T09:00:00",
        rule,
        """{"recurrenceOverrides": {"2027-01-05T15:00:00": {"title": "Extra"} $more}}""",
    )

    @Test
    fun anAddedDateTakesNothingOfTheOldRuleAlong() {
        val tuesdays = extra(daily.copy(count = 3)).following("2027-01-05T15:00:00")
        assertEquals(
            listOf("2027-01-05T15:00 Extra", "2027-01-12T15:00 Standup"),
            tuesdays.titled("2027-01-01", "2027-01-12"),
        )
    }

    @Test
    fun anAddedDateOfAnEndlessRuleKeepsOnlyRealExceptions() {
        val more =
            """
            , "2027-01-06T09:00:00": {"title": "Dropped"}, "2027-01-07T15:00:00": {"title": "Second extra"},
            "2027-01-12T09:00:00": {"title": "Planning"}
            """
        val tuesdays = extra(daily, more).following("2027-01-05T15:00:00")
        assertEquals(
            listOf("2027-01-05T15:00 Extra", "2027-01-07T15:00 Second extra", "2027-01-12T15:00 Planning"),
            tuesdays.titled("2027-01-01", "2027-01-12"),
        )
    }
}
