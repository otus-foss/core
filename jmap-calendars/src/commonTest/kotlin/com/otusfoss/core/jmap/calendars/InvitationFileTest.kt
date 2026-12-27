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
    private val ruby = ParticipantIdentity("r", calendarAddress = "mailto:ruby@example.org")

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
    fun anAnswerOfSomeoneNoLongerInvitedMovesNothing() {
        val stranger = listOf(ParticipantIdentity("s", calendarAddress = "mailto:someone@else.test"))

        val patch = InvitationFile(review(), stored(), stranger).saving("work", ParticipationStatus.Accepted)

        assertEquals(emptySet(), patch.keys)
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
    fun aCancellationOfTheSameSequenceLeavesAnEventThatChangedLater() {
        val cancellation = review(method = "cancel")
        val later = JsonPrimitive("2026-10-11T08:00:00Z")
        val putBack = CalendarEvent(JsonObject(stored().json + ("updated" to later)))

        assertFalse(file(cancellation, putBack).cancelled)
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

    @Test
    fun aGuestOfOneDateIsAskedAboutThatDate() {
        val series =
            withDates(
                "2026-10-21T14:00:00" to """{"participants/guest": {
            "calendarAddress": "mailto:ruby@example.org", "participationStatus": "needs-action"}}""",
            )
        val file = InvitationFile(series, stored = null, listOf(ruby))

        assertTrue(file.asksForAnswer)
        assertEquals("2026-10-21T14:00:00", file.invitedDate(file.current).json.text("start"))
        val saved = file.saving("work", ParticipationStatus.Accepted)
        val date = saved.getValue("recurrenceOverrides").jsonObject.getValue("2026-10-21T14:00:00")
        val guest = date.jsonObject.getValue("participants/guest").jsonObject
        assertEquals(JsonPrimitive("accepted"), guest["participationStatus"])

        // The server has it now, and the answer is given again.
        val stored = CalendarEvent(JsonObject(saved + ("id" to JsonPrimitive("e1"))))
        val again = InvitationFile(series, stored, listOf(ruby))
        assertEquals("accepted", again.participation)
        assertEquals(
            setOf("recurrenceOverrides/2026-10-21T14:00:00"),
            again.saving("work", ParticipationStatus.Declined).keys,
        )
    }

    @Test
    fun anAnswerForAStoredSeriesReplacesThoseOfItsDates() {
        val accepted = """{"participants/me/participationStatus": "accepted"}"""
        val stored = stored(more = """"recurrenceOverrides": {"2026-10-21T14:00:00": $accepted}, """)

        val patch = file(review(), stored).saving("home", ParticipationStatus.Declined)

        assertEquals(
            JsonPrimitive("declined"),
            patch["recurrenceOverrides/2026-10-21T14:00:00/participants~1me~1participationStatus"],
        )
        assertEquals(JsonPrimitive("declined"), patch["participants/me/participationStatus"])
    }

    @Test
    fun aNewerSeriesKeepsTheDateTheUserSetToFree() {
        val weekly = """"recurrenceRule": {"frequency": "weekly"}, """
        val free = """"recurrenceOverrides": {"2026-10-21T14:00:00": {"freeBusyStatus": "free"},
            "2026-10-22T14:00:00": {"freeBusyStatus": "free"}}, """
        val newer = CalendarEvent(JsonObject(review(sequence = 1).json + parsedObject("""{${weekly.dropLast(2)}}""")))

        val patch = file(newer, stored(more = weekly + free)).saving("home", ParticipationStatus.Accepted)

        // The 22nd is no date of the series any more.
        assertEquals(
            parsedObject("""{"2026-10-21T14:00:00": {"freeBusyStatus": "free"}}"""),
            patch["recurrenceOverrides"],
        )
    }

    @Test
    fun aNewerFileWithoutAZoneOrLengthTakesThemAway() {
        val floating = CalendarEvent(JsonObject(review(sequence = 1).json - "timeZone" - "duration"))

        val patch = file(floating, stored()).saving("home", ParticipationStatus.Accepted)

        assertEquals(JsonNull, patch["timeZone"])
        assertEquals(JsonNull, patch["duration"])
    }

    private fun parsedObject(json: String) = JmapJson.parseToJsonElement(json).jsonObject

    private fun withDates(vararg dates: Pair<String, String>): CalendarEvent {
        val overrides = JsonObject(dates.associate { (date, patch) -> date to parsedObject(patch) })
        return CalendarEvent(JsonObject(review().json + ("recurrenceOverrides" to overrides)))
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
