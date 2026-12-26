package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.GetMethod
import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.QueryMethod
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class PrincipalTest {
    /** As Stalwart 1.2.2 answers when eli6 shares a calendar, with the other capabilities left out. */
    private val answer =
        """
        {"accountId": "z", "state": "n", "notFound": [], "list": [
          {"id": "0", "type": "individual", "name": "eli6@cal.test", "description": "Eli Baum",
           "email": "eli6@cal.test", "timeZone": null, "capabilities": {
             "urn:ietf:params:jmap:mail": {},
             "urn:ietf:params:jmap:calendars": {"accountId": "0", "mayGetAvailability": true, "mayShareWith": true,
               "calendarAddress": "mailto:eli6@cal.test"}}},
          {"id": "r", "type": "location", "name": "Atrium", "capabilities": {}}]}
        """

    @Test
    fun readsWhoCanBeAskedAndInvited() {
        val (person, room) = GetMethod(PrincipalType, "z").decode(parse(answer)).list
        assertEquals(
            PrincipalCalendars(mayGetAvailability = true, calendarAddress = "mailto:eli6@cal.test"),
            person.capabilities.calendars,
        )
        assertEquals(true, person.hasAddress("ELI6@cal.test"))
        assertEquals(false, person.hasAddress("eli7@cal.test"))
        assertNull(room.capabilities.calendars)
        assertEquals(false, room.hasAddress(""))
    }

    @Test
    fun looksSomeoneUpByEmail() {
        val method = QueryMethod(PrincipalType, "z", principalEmailFilter("mailto:eli6@cal.test"))
        assertEquals(parse("""{"email": "eli6@cal.test"}"""), method.arguments()["filter"])
        assertEquals("Principal/query" to JmapCapability.PRINCIPALS, method.name to method.capability)
    }

    @Test
    fun asksWhenSomeoneIsBusy() {
        val method = availability()
        assertEquals("Principal/getAvailability", method.name)
        assertEquals(JmapCapability.PRINCIPALS_AVAILABILITY, method.capability)
        assertEquals(
            parse(
                """{"accountId": "z", "id": "0", "utcStart": "2026-10-14T00:00:00Z", "utcEnd": "2026-10-15T00:00:00Z",
                    "showDetails": false}""",
            ),
            method.arguments(),
        )
    }

    @Test
    fun readsBusyTimesAsInstants() {
        // Stalwart sends no `accountId` back.
        val busy =
            """{"list": [
                {"utcStart": "2026-10-14T07:00:00Z", "utcEnd": "2026-10-14T09:30:00Z", "busyStatus": "confirmed",
                 "event": null, "accountId": null},
                {"utcStart": "2026-10-14T11:00:00Z", "utcEnd": "2026-10-14T12:00:00Z"}]}"""
        assertEquals(
            listOf(
                BusyPeriod(instant("07:00"), instant("09:30"), "confirmed"),
                BusyPeriod(instant("11:00"), instant("12:00"), "unavailable"),
            ),
            availability().decode(parse(busy)),
        )
    }

    private fun availability() =
        GetAvailabilityMethod("z", "0", Instant.parse("2026-10-14T00:00:00Z"), Instant.parse("2026-10-15T00:00:00Z"))

    private fun instant(time: String) = Instant.parse("2026-10-14T$time:00Z")
}
