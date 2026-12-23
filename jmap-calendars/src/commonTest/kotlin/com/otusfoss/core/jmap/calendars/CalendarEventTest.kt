package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapJson
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.jsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.minutes

class CalendarEventTest {
    private fun period(
        start: String,
        duration: String,
        zone: String = "Europe/Zurich",
    ) = event("""{"start": "$start", "duration": "$duration", "timeZone": "$zone"}""").period(zurich)

    @Test
    fun readsAnInvitation() {
        val event =
            event(
                """
                {"uid": "u1", "title": "Review", "method": "REQUEST", "sequence": 2,
                 "locations": {"1": {"name": " "}, "2": {"name": "Studio 3"}},
                 "recurrenceRule": {"frequency": "weekly", "interval": 2},
                 "participants": {
                   "a": {"calendarAddress": "mailto:martin@example.com", "roles": {"owner": true}},
                   "b": {"calendarAddress": "mailto:Alex@example.com", "participationStatus": "accepted"}}}
                """,
            )
        assertEquals("request", event.method)
        assertEquals("Studio 3", event.place)
        assertEquals("weekly" to false, event.frequency to event.everyTime)
        assertEquals("mailto:martin@example.com", event.organizer)
        val me = event.participants.getValue("b")
        assertTrue(me.isSameAs(ParticipantIdentity("i", calendarAddress = "mailto:alex@example.com")))
        assertEquals("accepted", me.participationStatus)
    }

    @Test
    fun readsWhatAServerAlwaysSaysAndItsDefaults() {
        // An invitation as Stalwart keeps it for the invited, after the organizer took it back.
        val event =
            event(
                """
                {"@type": "Event", "id": "b", "calendarIds": {"b": true}, "title": "Review", "status": "cancelled",
                 "description": "Bring the plans", "isDraft": false, "isOrigin": false, "useDefaultAlerts": true,
                 "locations": {"l1": {"@type": "Location", "name": "Studio 3"}, "l2": {"name": "Atrium"}},
                 "alerts": {"d1": {"@type": "Alert", "trigger": {"@type": "OffsetTrigger", "offset": "-PT30M"}}}}
                """,
            )
        assertEquals("cancelled", event.status)
        assertEquals("Bring the plans", event.notes)
        assertEquals(listOf("Studio 3", "Atrium"), event.places)
        assertEquals(listOf("d1"), event.alerts.keys.toList())
        assertEquals(listOf(false, false, true), listOf(event.isOrigin, event.isDraft, event.useDefaultAlerts))
        val bare = event("{}")
        assertEquals(listOf(true, false, false), listOf(bare.isOrigin, bare.isDraft, bare.useDefaultAlerts))
        assertEquals("busy" to "", bare.freeBusyStatus to bare.notes)
    }

    @Test
    fun showsAnotherTimeZoneInTheReaders() =
        assertEquals(
            EventPeriod(LocalDateTime(2026, 10, 14, 16, 0), LocalDateTime(2026, 10, 14, 17, 30)),
            period("2026-10-14T10:00:00", "PT1H30M", "America/New_York"),
        )

    @Test
    fun wholeDaysFollowTheCalendarOverAClockChange() =
        assertEquals(
            LocalDateTime(2026, 10, 26, 0, 0),
            period("2026-10-25T00:00:00", "P1D")?.end,
        )

    @Test
    fun anAllDayEventKeepsItsDayInEveryZone() {
        val event =
            event(
                """{"start": "2026-10-15T00:00:00", "duration": "P1D", "timeZone": "Asia/Tokyo", "showWithoutTime": true}""",
            )
        assertEquals(LocalDateTime(2026, 10, 15, 0, 0), event.period(zurich)?.start)
    }

    @Test
    fun anUnreadableTimeIsNotGuessed() {
        assertNull(period("2026-10-14T10:00:00", "PT1H", "Custom/Zone"))
        assertNull(period("2026-10-14T10:00:00", "an hour"))
        assertNull(event("{}").period(zurich))
    }

    @Test
    fun readsDurations() {
        assertEquals(EventDuration(15, 90.minutes), eventDuration("P2W1DT1H30M"))
        assertNull(eventDuration("1H"))
    }

    @Test
    fun aParsedFileMayHoldNoEvents() {
        val method = ParseEventsMethod("acc", "b1")
        val answer = """{"accountId": "acc", "parsed": {"b1": [{"uid": "u1"}]}, "notFound": null}"""
        assertEquals(listOf("u1"), method.decode(JmapJson.parseToJsonElement(answer).jsonObject).map { it.uid })
        val none = """{"accountId": "acc", "parsed": null, "notParsable": ["b1"]}"""
        assertEquals(emptyList(), method.decode(JmapJson.parseToJsonElement(none).jsonObject))
    }

    @Test
    fun onlyWhatAFileSaysOfAnEventIsStored() {
        val parsed = event("""{"id": null, "method": "PUBLISH", "isDraft": false, "uid": "u1", "title": "Review"}""")
        assertEquals(parse("""{"uid": "u1", "title": "Review"}"""), parsed.storableProperties)
    }
}
