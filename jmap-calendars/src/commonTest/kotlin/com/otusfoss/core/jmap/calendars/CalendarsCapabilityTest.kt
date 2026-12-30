package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapJson
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CalendarsCapabilityTest {
    @Test
    fun readsWhetherTheUserMayCreateACalendar() {
        // As Stalwart 1.2.2 answers.
        val own =
            """
            {"maxCalendarsPerEvent": 10, "minDateTime": "0001-01-01T00:00:00Z", "maxDateTime": "9999-12-31T23:59:59Z",
             "maxExpandedQueryDuration": "P52W1D", "maxParticipantsPerEvent": 20, "mayCreateCalendar": true}
            """

        assertTrue(read(own).mayCreateCalendar)
        assertFalse(read("""{"mayCreateCalendar": false}""").mayCreateCalendar)
    }

    @Test
    fun anAccountThatDoesNotSaySoTakesNoCalendar() = assertFalse(read("{}").mayCreateCalendar)

    private fun read(capability: String) = JmapJson.decodeFromString(CalendarsCapability.serializer(), capability)
}
