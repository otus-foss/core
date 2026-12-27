package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.text
import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OccurrenceTimesTest {
    private val newYork = TimeZone.of("America/New_York")
    private val daily = RecurrenceRule(Frequency.Daily)
    private val weekly = RecurrenceRule(Frequency.Weekly)

    private fun periods(found: List<EventOccurrence>) = found.map { "${it.start} ${it.end}" }

    private fun single(
        start: String,
        duration: String,
        more: String = "",
    ) = event("""{"start": "$start", "duration": "$duration"$more}""")

    // Searching back as far as such a date lasts would build every date the series ever had.
    @Test
    fun aDateThatLastsForCenturiesIsSearchedForAYearBack() {
        val series = series("0001-01-01T10:00:00", daily, """{"duration": "P800000D"}""")

        val found = series.found("2026-03-01", "2026-03-31")

        assertEquals("2026-03-31T10:00", found.last().start.toString())
        assertTrue(found.size < 400, "${found.size}")
    }

    @Test
    fun aSeriesKeepsItsTimeOfDayOverBothTimeChanges() {
        val series = series("2026-03-22T09:00:00", weekly, """{"timeZone": "Europe/Zurich"}""")
        val expected = listOf("2026-03-22T09:00", "2026-03-29T09:00", "2026-10-25T09:00", "2026-11-01T09:00")
        val found = series.found("2026-03-22", "2026-03-29") + series.found("2026-10-25", "2026-11-01")
        assertEquals(expected, found.map { it.start.toString() })
    }

    // Europe and America change their clocks on different days.
    @Test
    fun anotherZoneSeesTheOffsetChangeBetweenTheTimeChanges() {
        val series = series("2026-03-04T15:00:00", weekly, """{"timeZone": "Europe/Zurich"}""")
        assertEquals(
            listOf("09:00", "10:00", "10:00", "10:00", "09:00"),
            series.found("2026-03-04", "2026-04-01", newYork).map { it.start.time.toString() },
        )
    }

    @Test
    fun aTimeThatTheClockSkipsMovesForwardAndATimeItRepeatsIsTheFirst() {
        val series = series("2026-03-28T02:30:00", daily, """{"timeZone": "Europe/Zurich"}""")
        assertEquals(
            listOf("02:30", "03:30", "02:30"),
            series.found("2026-03-28", "2026-03-30").map { it.start.time.toString() },
        )
        val repeated = series("2026-10-25T02:30:00", daily, """{"timeZone": "Europe/Zurich"}""")
        // The first 02:30 is still in summer time, which is 20:30 the evening before in New York.
        assertEquals(
            "2026-10-24T20:30",
            repeated
                .found("2026-10-24", "2026-10-24", newYork)
                .single()
                .start
                .toString(),
        )
    }

    @Test
    fun hoursAreExactAndDaysFollowTheCalendarOverATimeChange() {
        val spring = """, "timeZone": "Europe/Zurich""""
        assertEquals(
            listOf("2026-03-29T01:30 2026-03-29T03:30"),
            periods(single("2026-03-29T01:30:00", "PT1H", spring).found("2026-03-29", "2026-03-29")),
        )
        assertEquals(
            listOf("2026-03-28T12:00 2026-03-29T12:00"),
            periods(single("2026-03-28T12:00:00", "P1D", spring).found("2026-03-29", "2026-03-29")),
        )
    }

    @Test
    fun wholeDaysStayWholeDaysOverBothTimeChanges() {
        val allDay = """{"showWithoutTime": true, "duration": "P1D", "timeZone": "Asia/Tokyo"}"""
        val spring = series("2026-03-28T00:00:00", daily, allDay)
        assertEquals(
            listOf("2026-03-28T00:00 2026-03-29T00:00", "2026-03-29T00:00 2026-03-30T00:00"),
            periods(spring.found("2026-03-28", "2026-03-29")),
        )
        val autumn = series("2026-10-25T00:00:00", weekly, allDay)
        assertEquals(
            listOf("2026-11-01T00:00 2026-11-02T00:00"),
            periods(autumn.found("2026-11-01", "2026-11-01")),
        )
    }

    // Chile and Egypt move their clocks at midnight, so that midnight does not happen there.
    @Test
    fun wholeDaysStartAndEndAtMidnightWhereTheClockSkipsIt() {
        val allDay = """{"showWithoutTime": true, "duration": "P1D"}"""
        val santiago = TimeZone.of("America/Santiago")
        val cairo = TimeZone.of("Africa/Cairo")
        val saturday = single("2026-09-05T00:00:00", "P1D", """, "showWithoutTime": true""")
        assertEquals(
            listOf("2026-09-05T00:00 2026-09-06T00:00"),
            periods(saturday.found("2026-09-05", "2026-09-06", santiago)),
        )
        val days = series("2026-09-04T00:00:00", daily.copy(count = 2), allDay)
        assertTrue(days.found("2026-09-06", "2026-09-06", santiago).isEmpty())
        val friday = series("2026-04-17T00:00:00", weekly.copy(count = 2), allDay)
        assertEquals(
            listOf("2026-04-24T00:00 2026-04-25T00:00"),
            periods(friday.found("2026-04-24", "2026-04-24", cairo)),
        )
        assertEquals(
            "2026-04-24T00:00",
            friday
                .found("2026-04-24", "2026-04-24", cairo)
                .single()
                .start
                .toString(),
        )
        val moved = """{"showWithoutTime": true, "duration": "P1D",
            "recurrenceOverrides": {"2026-04-17T00:00:00": {"start": "2026-04-24T00:00:00"}}}"""
        val override = series("2026-04-17T00:00:00", weekly.copy(count = 1), moved)
        assertEquals(
            listOf("2026-04-24T00:00 2026-04-25T00:00"),
            periods(override.found("2026-04-24", "2026-04-24", cairo)),
        )
    }

    @Test
    fun aTokyoEventShowsOnTheDayBeforeForZurich() {
        val series = series("2026-10-15T07:00:00", weekly, """{"timeZone": "Asia/Tokyo"}""")
        assertEquals(listOf("2026-10-22T00:00 2026-10-22T01:00"), periods(series.found("2026-10-22", "2026-10-22")))
        val early = series("2026-10-15T06:00:00", weekly, """{"timeZone": "Asia/Tokyo"}""")
        assertEquals(listOf("2026-10-21T23:00 2026-10-22T00:00"), periods(early.found("2026-10-21", "2026-10-21")))
        assertTrue(early.found("2026-10-22", "2026-10-22").isEmpty())
    }

    @Test
    fun floatingTimesAreTheSameEverywhere() {
        val series = series("2026-10-14T09:00:00", daily)
        listOf(ZURICH, newYork, TimeZone.of("Pacific/Kiritimati")).forEach { zone ->
            assertEquals(
                "2026-10-20T09:00",
                series
                    .found("2026-10-20", "2026-10-20", zone)
                    .single()
                    .start
                    .toString(),
            )
        }
    }

    @Test
    fun anEventThatEndsAtMidnightDoesNotReachTheNextDay() {
        val late = series("2026-10-14T23:00:00", weekly)
        assertEquals(1, late.found("2026-10-14", "2026-10-14").size)
        assertTrue(late.found("2026-10-15", "2026-10-15").isEmpty())
        val instant = single("2026-10-15T00:00:00", "PT0S")
        assertEquals(1, instant.found("2026-10-15", "2026-10-15").size)
        assertTrue(instant.found("2026-10-14", "2026-10-14").isEmpty())
    }

    @Test
    fun anEventOverSeveralDaysIsFoundFromItsMiddle() {
        val trip = series("2026-10-01T18:00:00", RecurrenceRule(Frequency.Monthly), """{"duration": "P4DT2H"}""")
        assertEquals(listOf("2027-03-01T18:00 2027-03-05T20:00"), periods(trip.found("2027-03-04", "2027-03-04")))
    }

    @Test
    fun aSeriesThirtyYearsOldIsFoundWithoutItsPast() {
        val series = series("1996-10-14T09:00:00", RecurrenceRule(Frequency.Daily, interval = 3))
        assertEquals(listOf("2026-10-13", "2026-10-16"), series.dates("2026-10-12", "2026-10-17"))
    }

    @Test
    fun aSingleEventHasNoRecurrenceIdAndASeriesDoes() {
        val once = single("2026-10-14T09:00:00", "PT1H")
        val found = once.found("2026-10-14", "2026-10-14").single()
        assertNull(found.recurrenceId)
        assertEquals(once, found.event)
        val occurrence = series("2026-10-14T09:00:00", daily).found("2026-10-15", "2026-10-15").single()
        assertEquals(at("2026-10-15T09:00:00"), occurrence.recurrenceId)
        assertEquals("2026-10-15T09:00:00", occurrence.event.json.text("start"))
        assertEquals("2026-10-15T09:00:00", occurrence.event.recurrenceId)
        assertNull(occurrence.event.recurrence)
    }

    @Test
    fun anInvitationToOneOccurrenceIsASingleEvent() {
        val one = single("2026-10-15T09:00:00", "PT1H", """, "recurrenceId": "2026-10-15T09:00:00"""")
        assertNull(one.found("2026-10-15", "2026-10-15").single().recurrenceId)
    }

    @Test
    fun whatCannotBePlacedIsNotGuessed() {
        val zone = """{"timeZone": "Custom/Zone"}"""
        assertTrue(series("2026-10-14T09:00:00", daily, zone).found("2026-10-14", "2026-10-20").isEmpty())
        val duration = """{"duration": "an hour"}"""
        assertTrue(series("2026-10-14T09:00:00", daily, duration).found("2026-10-14", "2026-10-20").isEmpty())
        assertTrue(event("""{"recurrenceRule": {"frequency": "daily"}}""").found("2026-10-14", "2026-10-20").isEmpty())
    }

    @Test
    fun aRangeThatEndsBeforeItStartsIsEmpty() =
        assertTrue(series("2026-10-14T09:00:00", daily).found("2026-10-20", "2026-10-19").isEmpty())

    @Test
    fun anEventThatStartsTooFarForADateIsLeftOut() {
        val zone = """, "timeZone": "America/New_York""""
        val farStart = single("+999999999-12-31T23:00:00", "PT1H", zone)
        val farSeries = series("+999999999-12-31T23:00:00", daily)

        listOf(farStart, farSeries).forEach {
            assertEquals(emptyList(), it.found("2026-03-01", "2026-03-31"))
        }
    }

    @Test
    fun theDaysOfAStartTheClockSkipsAreCountedFromTheWrittenTime() {
        val event = single("2027-03-14T02:30:00", "P1D", """, "timeZone": "America/New_York"""")

        assertEquals(
            listOf("2027-03-14T03:30 2027-03-15T02:30"),
            periods(event.found("2027-03-14", "2027-03-15", newYork)),
        )
    }

    @Test
    fun aLengthKeepsTheFractionOfItsSeconds() {
        assertEquals(
            listOf("2026-03-01T10:00 2026-03-01T10:00:59.500"),
            periods(single("2026-03-01T10:00:00", "PT59.5S").found("2026-03-01", "2026-03-01")),
        )
    }

    @Test
    fun aLengthThatNamesNoAmountDoesNotRead() {
        listOf("P", "PT", "P1DT").forEach {
            assertEquals(emptyList(), single("2026-03-01T10:00:00", it).found("2026-03-01", "2026-03-01"), it)
        }
    }
}
