package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class OccurrenceEditTest {
    private val second = at("2026-10-21T09:00:00")
    private val third = at("2026-10-28T09:00:00")

    // Wednesdays at 9:00 from 14 October 2026.
    private fun standup(more: String = "{}") = series("2026-10-14T09:00:00", RecurrenceRule(Frequency.Weekly), more)

    private fun CalendarEvent.shown() =
        found("2026-10-01", "2026-11-05").map { "${it.start} ${it.event.title} ${it.event.place.orEmpty()}".trim() }

    private val places = """{"locations": {"1": {"name": "Studio"}, "2": {"name": "Cafe"}}}"""

    @Test
    fun theFirstChangeOfASeriesWritesItsOverrides() {
        val patch = standup().patchedOccurrence(second, json("""{"title": "Retro"}"""))
        assertEquals(json("""{"recurrenceOverrides": {"2026-10-21T09:00:00": {"title": "Retro"}}}"""), patch)
        assertEquals("2026-10-21T09:00 Retro", standup().applying(patch).shown()[1])
        assertEquals("2026-10-28T09:00 Standup", standup().applying(patch).shown()[2])
    }

    @Test
    fun aLaterChangeJoinsTheOverrideOfThatOccurrence() {
        val event = standup("""{"recurrenceOverrides": {"2026-10-21T09:00:00": {"title": "Retro"}}}""")
        val patch = event.patchedOccurrence(second, json("""{"start": "2026-10-22T11:00:00"}"""))
        assertEquals(json("""{"recurrenceOverrides/2026-10-21T09:00:00/start": "2026-10-22T11:00:00"}"""), patch)
        assertEquals("2026-10-22T11:00 Retro", event.applying(patch).shown()[1])
    }

    @Test
    fun aValueThatIsTheSeriesAgainLeavesTheOverride() {
        val override = """{"title": "Retro", "start": "2026-10-22T11:00:00"}"""
        val event = standup("""{"recurrenceOverrides": {"2026-10-21T09:00:00": $override}}""")
        val back = json("""{"title": "Standup", "start": "2026-10-21T09:00:00"}""")
        val patch = event.patchedOccurrence(second, back)
        val own = "recurrenceOverrides/2026-10-21T09:00:00"
        assertEquals(json("""{"$own/title": null, "$own/start": null}"""), patch)
        assertEquals(standup().shown(), event.applying(patch).shown())
    }

    // Without it, a server would not tell the organizer that the user comes after all.
    @Test
    fun anAnswerThatIsTheSeriesAgainStaysOnItsDate() {
        val me = """{"calendarAddress": "mailto:eli6@cal.test", "participationStatus": "accepted"}"""
        val answer = "participants/p/participationStatus"
        val dates = """{"2026-10-21T09:00:00": {"$answer": "declined"}}"""
        val event = standup("""{"participants": {"p": $me}, "recurrenceOverrides": $dates}""")
        val patch = event.patchedOccurrence(second, json("""{"$answer": "accepted"}"""))
        assertEquals(
            json("""{"recurrenceOverrides/2026-10-21T09:00:00/participants~1p~1participationStatus": "accepted"}"""),
            patch,
        )
    }

    @Test
    fun nothingToChangeIsAnEmptyPatch() {
        assertTrue(standup().patchedOccurrence(second, json("""{"title": "Standup"}""")).isEmpty())
        val event = standup("""{"recurrenceOverrides": {"2026-10-21T09:00:00": {"title": "Retro"}}}""")
        assertTrue(event.patchedOccurrence(second, json("""{"title": "Retro"}""")).isEmpty())
    }

    private val defaulted =
        """{"useDefaultAlerts": true, "alerts": {"d": {"trigger": {"offset": "-PT15M"}}}}"""

    // The series shows the calendar's alerts there, which stop counting once an occurrence leaves the defaults.
    @Test
    fun leavingTheDefaultAlertsKeepsTheAlertsThatAreNamed() {
        val own = """"alerts": {"d": {"trigger": {"offset": "-PT15M"}}}"""
        val patch = standup(defaulted).patchedOccurrence(second, json("""{"useDefaultAlerts": false, $own}"""))
        assertEquals(
            json("""{"recurrenceOverrides": {"2026-10-21T09:00:00": {"useDefaultAlerts": false, $own}}}"""),
            patch,
        )
    }

    @Test
    fun aLaterChoiceOfTheSameAlertsStaysWithTheOccurrence() {
        val override = """{"useDefaultAlerts": false, "alerts": {"r1": {"trigger": {"offset": "-PT1H"}}}}"""
        val event =
            standup(
                """{"useDefaultAlerts": true, "alerts": {"d": {"trigger": {"offset": "-PT15M"}}},
                    "recurrenceOverrides": {"2026-10-21T09:00:00": $override}}""",
            )
        val patch = event.patchedOccurrence(second, json("""{"alerts": {"d": {"trigger": {"offset": "-PT15M"}}}}"""))
        assertEquals(
            json(
                """{"recurrenceOverrides/2026-10-21T09:00:00":
                    {"useDefaultAlerts": false, "alerts": {"d": {"trigger": {"offset": "-PT15M"}}}}}""",
            ),
            patch,
        )
    }

    @Test
    fun removingAPropertyRemovesItFromOneOccurrence() {
        val event = standup(places)
        val patch = event.patchedOccurrence(second, json("""{"locations": null}"""))
        assertEquals(
            json("""{"recurrenceOverrides": {"2026-10-21T09:00:00": {"locations": null}}}"""),
            patch,
        )
        assertEquals(
            listOf("Studio", null, "Studio"),
            event.applying(patch).found("2026-10-14", "2026-10-28").map { it.event.place },
        )
    }

    @Test
    fun changesInsideAndAroundAnEarlierPatchNeverOverlap() {
        val event = standup(places)
        val inside = event.patchedOccurrence(second, json("""{"locations/1/name": "Roof"}"""))
        val around =
            event
                .applying(
                    inside,
                ).patchedOccurrence(second, json("""{"locations": {"3": {"name": "Hall"}}}"""))
        val edited = event.applying(inside).applying(around)
        assertEquals("2026-10-21T09:00 Standup Hall", edited.shown()[1])
        val within = edited.patchedOccurrence(second, json("""{"locations/3/name": "Attic"}"""))
        assertEquals(
            json("""{"recurrenceOverrides/2026-10-21T09:00:00": {"locations": {"3": {"name": "Attic"}}}}"""),
            within,
        )
        assertEquals("2026-10-21T09:00 Standup Attic", edited.applying(within).shown()[1])
    }

    @Test
    fun aMovedOccurrenceKeepsItsIdForTheNextChange() {
        val event = standup()
        val moved = event.applying(event.patchedOccurrence(second, json("""{"start": "2026-10-23T15:00:00"}""")))
        val found = moved.found("2026-10-23", "2026-10-23").single()
        assertEquals(second, found.recurrenceId)
        val renamed = moved.applying(moved.patchedOccurrence(second, json("""{"title": "Retro"}""")))
        assertEquals("2026-10-23T15:00 Retro", renamed.shown()[1])
    }

    @Test
    fun aChangeThatOneOccurrenceCannotHaveIsRefused() {
        listOf("recurrenceRule", "calendarIds", "calendarIds/b", "uid", "participants/a/calendarAddress").forEach {
            assertFailsWith<IllegalArgumentException>(it) {
                standup().patchedOccurrence(second, json("""{"$it": null}"""))
            }
        }
        assertFailsWith<IllegalArgumentException> {
            standup().patchedOccurrence(second, json("""{"locations/9/name": "Roof"}"""))
        }
        assertFailsWith<IllegalArgumentException> {
            standup().patchedOccurrence(at("2026-10-22T09:00:00"), json("""{"title": "Retro"}"""))
        }
        assertFailsWith<IllegalArgumentException> {
            series("2026-10-14T09:00:00", null).patchedOccurrence(at("2026-10-14T09:00:00"), json("{}"))
        }
    }

    @Test
    fun excludingAnOccurrenceLeavesTheOthers() {
        val first = standup().applying(standup().excludedOccurrence(at("2026-10-14T09:00:00")))
        assertEquals(listOf("2026-10-21", "2026-10-28"), first.dates("2026-10-01", "2026-10-31"))
        val both = first.applying(first.excludedOccurrence(third))
        assertEquals(listOf("2026-10-21", "2026-11-04"), both.dates("2026-10-01", "2026-11-05"))
    }

    @Test
    fun anExcludedOccurrenceStillCounts() {
        val event = series("2026-10-14T09:00:00", RecurrenceRule(Frequency.Weekly, count = 3))
        val edited = event.applying(event.excludedOccurrence(second))
        assertEquals(listOf("2026-10-14", "2026-10-28"), edited.dates("2026-10-01", "2026-12-31"))
    }

    @Test
    fun excludingAnAddedDateTakesItsOverrideOut() {
        val event = standup("""{"recurrenceOverrides": {"2026-10-16T09:00:00": {"title": "Extra"}}}""")
        val patch = event.excludedOccurrence(at("2026-10-16T09:00:00"))
        assertEquals(json("""{"recurrenceOverrides/2026-10-16T09:00:00": null}"""), patch)
        assertEquals(standup().shown(), event.applying(patch).shown())
    }

    @Test
    fun aWholeDayOccurrenceCanChangeAndGo() {
        val event =
            series(
                "2026-10-14T00:00:00",
                RecurrenceRule(Frequency.Daily, count = 3),
                """{"showWithoutTime": true, "duration": "P1D"}""",
            )
        val day = at("2026-10-15T00:00:00")
        val longer = event.applying(event.patchedOccurrence(day, json("""{"duration": "P2D"}""")))
        assertEquals(
            "2026-10-17T00:00",
            longer
                .found("2026-10-16", "2026-10-16")
                .first()
                .end
                .toString(),
        )
        val gone = longer.applying(longer.excludedOccurrence(day))
        assertEquals(listOf("2026-10-14", "2026-10-16"), gone.dates("2026-10-01", "2026-10-31"))
    }

    @Test
    fun aStoredPathThatDoesNotReadRefusesTheChange() {
        val event = standup("""{"recurrenceOverrides": {"2026-10-21T09:00:00": {"x~y": 1, "title": "Retro"}}}""")
        assertFailsWith<IllegalArgumentException> { event.patchedOccurrence(second, json("""{"title": "New"}""")) }
    }
}
