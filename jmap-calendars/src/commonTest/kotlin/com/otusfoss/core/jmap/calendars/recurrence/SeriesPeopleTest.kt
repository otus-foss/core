package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.EventBuilder
import com.otusfoss.core.jmap.calendars.ParticipantIdentity
import com.otusfoss.core.jmap.calendars.ParticipationStatus
import com.otusfoss.core.jmap.calendars.edited
import com.otusfoss.core.jmap.calendars.eventPatch
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration

/** Edits of a whole series and what its single occurrences say about the same people and things. */
class SeriesPeopleTest {
    private val me = ParticipantIdentity("a", "Eli Baum", "mailto:eli5@cal.test")
    private val guest = ParticipantIdentity("b", calendarAddress = "mailto:eli6@cal.test")
    private val second = at("2026-10-21T09:00:00")

    private val people =
        """
        "participants": {"o": {"calendarAddress": "mailto:eli5@cal.test", "roles": {"owner": true}},
          "p": {"calendarAddress": "mailto:eli6@cal.test", "participationStatus": "needs-action"}}
        """

    private fun standup(more: String) = series("2026-10-14T09:00:00", RecurrenceRule(Frequency.Weekly), more)

    private fun CalendarEvent.after(edit: EventBuilder.() -> Unit) = applying(eventPatch(this, edited(edit)))

    private fun CalendarEvent.override(id: String = "2026-10-21T09:00:00") =
        (json["recurrenceOverrides"] as? JsonObject)?.get(id)

    private val moved =
        """{"start": "2026-10-22T15:00:00", "title": "Moved", "participants/p/participationStatus": "declined"}"""

    @Test
    fun aRemovedPersonLeavesTheirOccurrenceWhereItWas() {
        val event = standup("""{$people, "recurrenceOverrides": {"2026-10-21T09:00:00": $moved}}""")
        val alone = event.after { people(me, emptyMap()) }
        assertEquals(json("""{"start": "2026-10-22T15:00:00", "title": "Moved"}"""), alone.override())
        assertEquals("2026-10-22T15:00 Moved", alone.titled("2026-10-22", "2026-10-22").single())
        assertEquals(
            json("""{"recurrenceOverrides/2026-10-21T09:00:00": {"start": "2026-10-22T15:00:00", "title": "Again"}}"""),
            alone.patchedOccurrence(second, json("""{"title": "Again"}""")),
        )
    }

    @Test
    fun aRemovedPlaceLeavesNoPathInASingleOccurrence() {
        val override = """{"title": "Retro", "locations/l1/name": "Roof", "locations/x": {"name": "Yard"}}"""
        val event =
            standup(
                """{"locations": {"l1": {"name": "Studio"}}, "recurrenceOverrides": {"2026-10-21T09:00:00": $override}}""",
            )
        assertEquals(json("""{"title": "Retro"}"""), event.after { place("") }.override())
        val two =
            standup(
                """{"locations": {"l1": {"name": "Studio"}, "l2": {"name": "Cafe"}},
                    "recurrenceOverrides": {"2026-10-21T09:00:00": $override}}""",
            )
        assertEquals(
            json("""{"title": "Retro", "locations/x": {"name": "Yard"}}"""),
            two.after { place("") }.override(),
        )
    }

    @Test
    fun aRemovedReminderLeavesNoPathInASingleOccurrence() {
        val override = """{"title": "Retro", "alerts/a/trigger": {"offset": "-PT5M"}}"""
        val event =
            standup(
                """{"alerts": {"a": {"trigger": {"offset": "-PT1H"}}},
                    "recurrenceOverrides": {"2026-10-21T09:00:00": $override}}""",
            )
        assertEquals(json("""{"title": "Retro"}"""), event.after { reminders(emptyList<Duration>()) }.override())
    }

    // Other servers and clients can write an answer as the whole participant, or as all of them.
    private val answeredWhole =
        """
        {$people, "recurrenceOverrides": {
          "2026-10-21T09:00:00": {"participants/p/participationStatus": "declined"},
          "2026-10-28T09:00:00": {"participants/p":
            {"calendarAddress": "mailto:eli6@cal.test", "participationStatus": "declined"}},
          "2026-11-04T09:00:00": {"participants": {"o": {"calendarAddress": "mailto:eli5@cal.test"},
            "p": {"calendarAddress": "mailto:eli6@cal.test", "participationStatus": "declined"}}}}}
        """

    private fun CalendarEvent.answers() =
        found("2026-10-21", "2026-11-04").map {
            it.event.participants
                .getValue("p")
                .participationStatus
        }

    @Test
    fun anAnswerForTheSeriesReachesOccurrencesThatHoldWholePeople() {
        val accepted = standup(answeredWhole).after { answer(listOf(guest), ParticipationStatus.Accepted) }
        assertEquals(listOf("accepted", "accepted", "accepted"), accepted.answers())
    }

    @Test
    fun askingAgainReachesOccurrencesThatHoldWholePeople() {
        val asked = standup(answeredWhole).after { askAgain() }
        assertEquals(listOf("needs-action", "needs-action", "needs-action"), asked.answers())
        val late =
            asked
                .found("2026-10-28", "2026-10-28")
                .single()
                .event.participants
                .getValue("p")
        assertEquals(JsonPrimitive(true), late.json["expectReply"])
    }
}
