package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.ParticipantIdentity
import com.otusfoss.core.jmap.calendars.edited
import com.otusfoss.core.jmap.calendars.eventPatch
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.minutes

/** What the series gains takes no key that one of its dates already uses for something else. */
class SeriesGuestsTest {
    private val me = ParticipantIdentity("a", "Alex Weber", "mailto:alex@cal.test")
    private val first = "2026-10-14T09:00:00"
    private val second = "2026-10-21T09:00:00"

    private fun weekly(more: String) = series(first, RecurrenceRule(Frequency.Weekly), more)

    private fun person(
        name: String,
        owner: Boolean = false,
    ): String {
        val roles = if (owner) """, "roles": {"owner": true}""" else ""
        return """{"calendarAddress": "mailto:$name@cal.test"$roles}"""
    }

    /** As a server stores a date's guest: the series has the organizer it added, the date the rest. */
    private val byPath =
        weekly(
            """{"participants": {"o": ${person("alex", owner = true)}},
                "recurrenceOverrides": {"$second": {"participants/p1": ${person("eli")}}}}""",
        )

    /** As the app writes it before the server answered: the date holds everyone. */
    private val whole =
        weekly(
            """{"recurrenceOverrides": {"$second":
                  {"participants": {"p1": ${person("eli")}, "p2": ${person("alex", owner = true)}}}}}""",
        )

    /** As the form does it: the people of one date, changed, and written for every date. */
    private fun CalendarEvent.inviteAll(
        vararg names: String,
        from: String = first,
    ): CalendarEvent = applying(patchedSeries(at(from), inviting(from, names)))

    private fun CalendarEvent.inviteOn(
        date: String,
        vararg names: String,
    ): CalendarEvent = applying(patchedOccurrence(at(date), inviting(date, names)))

    private fun CalendarEvent.inviting(
        date: String,
        names: Array<out String>,
    ): JsonObject {
        val shown = found(date.take(10), date.take(10)).single().event
        return eventPatch(shown, shown.edited { people(me, names.associate { "$it@cal.test" to null }) })
    }

    private fun CalendarEvent.guests(date: String): List<String> =
        found(date.take(10), date.take(10))
            .single()
            .event.participants.values
            .mapNotNull { it.email?.substringBefore('@') }
            .sorted()

    @Test
    fun someoneInvitedToEveryDateJoinsTheGuestADateHasByItsPath() {
        val invited = byPath.inviteAll("mara")
        assertEquals(listOf("alex", "eli", "mara"), invited.guests(second))
        assertEquals(listOf("alex", "mara"), invited.guests(first))
    }

    @Test
    fun someoneInvitedToEveryDateJoinsTheGuestsADateHoldsWhole() {
        val invited = whole.inviteAll("mara")
        assertEquals(listOf("alex", "eli", "mara"), invited.guests(second))
        assertEquals(listOf("alex", "mara"), invited.guests(first))
    }

    @Test
    fun someoneADateAlreadyHasIsOneGuestThereAfterJoiningEveryDate() {
        assertEquals(listOf("alex", "eli"), byPath.inviteAll("eli").guests(second))
        assertEquals(listOf("alex", "eli"), whole.inviteAll("eli").guests(second))
    }

    // A server drops what a date only repeats, so a later change must not count on it.
    @Test
    fun aDateWithTheSeriesOwnGuestsSaysNothingAboutThem() {
        val nothing = json("""{"$second": {}}""")
        val joined = weekly("{}").inviteOn(second, "eli").inviteAll("eli")
        assertEquals(nothing, joined.json["recurrenceOverrides"])
        val left = joined.inviteOn(second, "eli", "nina").inviteOn(second, "eli")
        assertEquals(nothing, left.json["recurrenceOverrides"])
    }

    @Test
    fun aKeyADateTookAwayIsNotGivenToSomeoneNew() {
        val event =
            weekly(
                """{"participants": {"p1": ${person("alex", owner = true)}},
                    "recurrenceOverrides": {"$second": {"participants/p2": null}}}""",
            )
        assertEquals(listOf("alex", "mara"), event.inviteAll("mara").guests(second))
    }

    @Test
    fun invitingOnTheSeriesItselfAlsoLeavesADateItsGuest() {
        listOf(byPath, whole).forEach { event ->
            val after = event.applying(eventPatch(event, event.edited { people(me, mapOf("mara@cal.test" to null)) }))
            assertEquals(true, "eli" in after.guests(second), "$after")
        }
    }

    @Test
    fun aNewPlaceAndReminderTakeNoKeyOfADate() {
        val event =
            weekly(
                """{"recurrenceOverrides": {
                      "$second": {"locations/l1": {"name": "Roof"}, "alerts/r1/trigger": {"offset": "-PT1H"}},
                      "2026-10-28T09:00:00": {"locations": {"l2": {"name": "Yard"}},
                        "alerts": {"r2": {"trigger": {"offset": "-PT2H"}}}}}}""",
            )
        val after =
            event.edited {
                place("Studio")
                reminders(listOf(5.minutes))
            }
        assertEquals(setOf("l3"), (after.json["locations"] as JsonObject).keys)
        assertEquals(setOf("r3"), after.alerts.keys)
    }
}
