package com.otusfoss.core.jmap.calendars

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CalendarFileTest {
    @Test
    fun theTypeOrTheNameMarksACalendarFile() {
        assertTrue(isCalendarFile("Text/Calendar; method=REQUEST"))
        assertTrue(isCalendarFile("application/ics"))
        assertTrue(isCalendarFile("application/octet-stream", "Invite.ICS"))
        assertFalse(isCalendarFile("application/pdf", "calendar.pdf"))
    }

    @Test
    fun aFileHoldsOneEventWhenEveryPartHasItsUid() {
        val date = event("""{"uid": "a", "recurrenceId": "2026-10-14T09:00:00"}""")
        val series = event("""{"uid": "a"}""")

        assertEquals(series, listOf(date, series).singleEvent())
        assertEquals(date, listOf(date).singleEvent())
        assertNull(listOf(series, event("""{"uid": "b"}""")).singleEvent())
        assertNull(listOf(event("{}")).singleEvent())
    }

    @Test
    fun theSequenceSaysWhichVersionIsNewerAndThenTheTimeItChanged() {
        val first = event("""{"sequence": 1, "updated": "2026-10-10T08:00:00Z"}""")
        val second = event("""{"sequence": 2, "updated": "2026-10-09T08:00:00Z"}""")
        val later = event("""{"sequence": 1, "updated": "2026-10-11T08:00:00Z"}""")
        val undated = event("""{"sequence": 1}""")

        assertTrue(second.isNewerThan(first))
        assertTrue(later.isNewerThan(first))
        assertFalse(first.isNewerThan(later))
        assertFalse(later.isNewerThan(undated), "Without a time only the sequence counts")
    }

    @Test
    fun anOccurrenceNamedInAnotherZoneIsTheSameOne() {
        val own = event("""{"recurrenceId": "2027-03-08T10:00:00", "timeZone": "Europe/Zurich"}""")
        val utc = event("""{"recurrenceId": "2027-03-08T09:00:00", "recurrenceIdTimeZone": "Etc/UTC"}""")
        val floating = event("""{"recurrenceId": "2027-03-08T10:00:00"}""")

        assertTrue(own.isSameOccurrence(utc))
        assertTrue(own.isSameOccurrence(floating), "Without a zone the local time counts")
        assertFalse(utc.isSameOccurrence(floating))
        assertFalse(event("{}").isSameOccurrence(event("{}")))
    }
}
