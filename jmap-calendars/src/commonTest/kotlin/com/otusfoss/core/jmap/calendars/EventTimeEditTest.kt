package com.otusfoss.core.jmap.calendars

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.JsonNull
import kotlin.test.Test
import kotlin.test.assertEquals

class EventTimeEditTest {
    private fun timed(
        duration: String,
        zone: String,
        start: String = "2026-10-14T16:00:00",
    ) = event("""{"start": "$start", "duration": "$duration", "timeZone": "$zone"}""")

    @Test
    fun anUnchangedTimeKeepsItsWriting() {
        val week = timed("P1W", "Europe/Zurich")
        assertEquals(parse("{}"), week.patchFor { time(at(14, 16), at(21, 16), zurich) })
    }

    @Test
    fun anEventKeepsItsOwnTimeZone() {
        val tokyo = timed("PT1H", "Asia/Tokyo")
        // 16:00 in Tokyo is 09:00 in Zurich; an hour later there is 17:00.
        assertEquals(
            parse("""{"start": "2026-10-14T17:00:00"}"""),
            tokyo.patchFor { time(at(14, 10), at(14, 11), zurich) },
        )
    }

    @Test
    fun aFloatingEventStaysFloating() {
        val floating = event("""{"start": "2026-10-14T09:00:00", "duration": "PT1H"}""")
        assertEquals(
            parse("""{"start": "2026-10-14T10:00:00", "duration": "PT2H"}"""),
            floating.patchFor { time(at(14, 10), at(14, 12), zurich) },
        )
    }

    @Test
    fun aLengthOverAClockChangeIsExact() {
        val event = timed("PT1H", "Europe/Zurich")
        // The clocks go back at 03:00 on 25 October 2026, so 01:00 to 04:00 is four hours.
        assertEquals(
            parse("""{"start": "2026-10-25T01:00:00", "duration": "PT4H"}"""),
            event.patchFor { time(at(25, 1), at(25, 4), zurich) },
        )
    }

    @Test
    fun wholeDaysHaveNoTimeZone() {
        assertEquals(
            parse(
                """{"showWithoutTime": true, "start": "2026-10-14T00:00:00", "duration": "P2D", "timeZone": null}""",
            ),
            timed("PT1H", "Asia/Tokyo").patchFor { time(at(14, 0), at(16, 0), zurich, allDay = true) },
        )
    }

    @Test
    fun aWholeDayEventMadeTimedTakesTheGivenZone() {
        val wholeDay = event("""{"start": "2026-10-14T00:00:00", "duration": "P1D", "showWithoutTime": true}""")
        assertEquals(
            parse(
                """{"showWithoutTime": false, "start": "2026-10-14T09:00:00", "duration": "PT30M",
                    "timeZone": "Europe/Zurich"}""",
            ),
            wholeDay.patchFor { time(at(14, 9), at(14, 9, 30), zurich) },
        )
    }

    @Test
    fun plainUtcGetsAZoneNameServersTake() {
        val new = newEvent("b") { time(at(14, 9), at(14, 10), TimeZone.UTC) }
        assertEquals("Etc/UTC", new.timeZone)
    }

    // The clocks skip 02:30 on 28 March 2027, so the app shows 03:30 to 04:30.
    @Test
    fun aNewEndLeavesAStartTheClockSkips() {
        assertEquals(
            parse("""{"duration": "PT1H30M"}"""),
            timed("PT1H", "Europe/Zurich", "2027-03-28T02:30:00").patchFor {
                time(LocalDateTime(2027, 3, 28, 3, 30), LocalDateTime(2027, 3, 28, 5, 0), zurich)
            },
        )
    }

    // 01:30 UTC is the second 02:30 in Zurich on 25 October 2026.
    @Test
    fun aNewEndLeavesAStartInTheHourThatComesTwice() {
        assertEquals(
            parse("""{"duration": "PT2H"}"""),
            timed("PT1H", "Etc/UTC", "2026-10-25T01:30:00").patchFor { time(at(25, 2, 30), at(25, 4, 30), zurich) },
        )
    }

    @Test
    fun wholeDaysHaveNoZoneToEndInEither() {
        val flight =
            event(
                """{"start": "2026-10-14T16:00:00", "duration": "PT9H", "timeZone": "Europe/Zurich",
            "endTimeZone": "America/New_York"}""",
            )

        val patch = flight.patchFor { time(at(14, 0), at(15, 0), zurich, allDay = true) }

        assertEquals(JsonNull, patch["endTimeZone"])
    }

    // Picked as 02:30 to 03:00 on the night the clocks skip from 02:00 to 03:00.
    @Test
    fun aStartTheClockSkipsKeepsTheLengthPicked() {
        val new = newEvent("b") { time(LocalDateTime(2027, 3, 28, 2, 30), LocalDateTime(2027, 3, 28, 3, 0), zurich) }

        assertEquals(LocalDateTime(2027, 3, 28, 4, 0), new.period(zurich)?.end)
        assertEquals(LocalDateTime(2027, 3, 28, 3, 30), new.period(zurich)?.start)
    }
}
