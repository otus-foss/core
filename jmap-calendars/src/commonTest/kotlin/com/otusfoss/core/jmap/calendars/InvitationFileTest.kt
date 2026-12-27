package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapJson
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class InvitationFileTest {
    @Test
    fun aFileWithNothingStoredBecomesTheEventWithTheAnswer() {
        val event = CalendarEvent(file(review()).saving("work", ParticipationStatus.Accepted))

        assertEquals(setOf("work"), event.calendarIds)
        assertEquals("accepted", event.answer())
        assertNull(event.method)
        assertNull(event.id)
    }

    @Test
    fun theAnswerCountsForTheDatesOfASeriesToo() {
        val asked = JsonObject(mapOf("participants/me/participationStatus" to JsonPrimitive("needs-action")))
        val dates = JsonObject(mapOf("2026-10-21T14:00:00" to asked))
        val series = CalendarEvent(JsonObject(review().json + ("recurrenceOverrides" to dates)))

        val event = file(series).saving("work", ParticipationStatus.Declined)

        val date = event.getValue("recurrenceOverrides").jsonObject.getValue("2026-10-21T14:00:00")
        assertEquals(JsonPrimitive("declined"), date.jsonObject["participants/me/participationStatus"])
    }

    @Test
    fun aGuestWhoGivesTheUsersAddressAsTheirEmailKeepsTheirAnswer() {
        val ruby = """{"calendarAddress": "mailto:ruby@example.org", "email": "ada@example.org"}"""
        val invited = review().json.getValue("participants").jsonObject
        val both = JsonObject(mapOf("ruby" to JmapJson.parseToJsonElement(ruby)) + invited)
        val parsed = CalendarEvent(JsonObject(review().json + ("participants" to both)))

        val saved = CalendarEvent(file(parsed).saving("work", ParticipationStatus.Accepted))

        assertEquals("accepted", saved.answer())
        assertEquals("needs-action", saved.participants.getValue("ruby").participationStatus)
    }

    @Test
    fun anEventWithoutAnAnswerIsStoredAsTheFileHasIt() {
        val event = CalendarEvent(file(review(method = "publish")).saving("work", answer = null))

        assertEquals("needs-action", event.answer())
    }

    @Test
    fun aStoredEventTakesOnlyTheAnswer() {
        val patch = file(review(), stored()).saving("home", ParticipationStatus.Tentative)

        assertEquals(mapOf("participants/me/participationStatus" to JsonPrimitive("tentative")), patch.toMap())
    }

    @Test
    fun anotherCalendarTakesTheStoredEvent() {
        val patch = file(review(), stored()).saving("work", answer = null)

        assertEquals(setOf("calendarIds"), patch.keys)
    }

    @Test
    fun aNewerFileChangesTheEventAndLeavesWhatIsTheUsers() {
        val before = stored(more = """"alerts": {}, "locations": {"l": {"name": "Studio 3"}}, """)

        val file = file(review(start = "2026-10-15T14:00:00", sequence = 1), before)
        val patch = file.saving("home", ParticipationStatus.Accepted)

        assertTrue(file.brings)
        assertEquals("needs-action", file.participation, "The new time asks again")
        assertEquals(JsonPrimitive("2026-10-15T14:00:00"), patch["start"])
        assertEquals(JsonNull, patch["locations"])
        assertTrue("alerts" !in patch && "uid" !in patch)
    }

    @Test
    fun anOlderFileNeverTakesANewerEventBack() {
        val now = stored(start = "2026-10-15T14:00:00", sequence = 1, answer = "declined")

        val file = file(review(), now)

        assertEquals("2026-10-15T14:00:00", file.current.json.text("start"))
        assertEquals("declined", file.participation)
    }

    @Test
    fun aCancellationCountsUnlessTheEventChangedAfterIt() {
        val cancellation = review(method = "cancel", sequence = 1)

        assertTrue(file(cancellation).cancelled)
        assertTrue(file(cancellation, stored()).cancelled)
        assertFalse(file(cancellation, stored(sequence = 2)).cancelled)
    }

    @Test
    fun onlyAGuestIsAskedForAnAnswer() {
        val stranger = ParticipantIdentity("s", calendarAddress = "mailto:someone@else.test")
        val martin = ParticipantIdentity("m", calendarAddress = "MAILTO:Martin@example.org")

        assertTrue(file(review()).asksForAnswer)
        assertFalse(file(review(method = "publish")).asksForAnswer)
        assertFalse(InvitationFile(review(), stored = null, listOf(stranger)).asksForAnswer)
        assertTrue(InvitationFile(review(), stored = null, listOf(martin)).ownEvent)
        assertFalse(file(review()).ownEvent)
    }

    private fun file(
        parsed: CalendarEvent,
        stored: CalendarEvent? = null,
    ) = InvitationFile(parsed, stored, listOf(ParticipantIdentity("a", calendarAddress = "mailto:ada@example.org")))

    private fun CalendarEvent.answer() = participants.getValue("me").participationStatus

    /** Martin's invitation of Ada to a review, as its file brings it. */
    private fun review(
        start: String = "2026-10-14T14:00:00",
        sequence: Int = 0,
        method: String = "request",
    ) = review(start, sequence, "needs-action", """"id": null, "calendarIds": null, "method": "$method", """)

    /** The same event as the server keeps it in the calendar `home`. */
    private fun stored(
        start: String = "2026-10-14T14:00:00",
        sequence: Int = 0,
        answer: String = "accepted",
        more: String = "",
    ) = review(start, sequence, answer, """"id": "e1", "calendarIds": {"home": true}, $more""")

    private fun review(
        start: String,
        sequence: Int,
        answer: String,
        more: String,
    ) = event(
        """
        {"@type": "Event", "uid": "review", "title": "Poster design review", $more
         "sequence": $sequence, "updated": "2026-10-10T08:00:0${sequence}Z",
         "start": "$start", "duration": "PT1H30M", "timeZone": "Europe/Zurich",
         "organizerCalendarAddress": "mailto:martin@example.org",
         "participants": {
           "martin": {"calendarAddress": "mailto:martin@example.org",
             "roles": {"owner": true}, "participationStatus": "accepted"},
           "me": {"calendarAddress": "mailto:Ada@example.org", "participationStatus": "$answer"}}}
        """,
    )
}
