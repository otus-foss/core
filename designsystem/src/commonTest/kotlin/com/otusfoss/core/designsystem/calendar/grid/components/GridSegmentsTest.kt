package com.otusfoss.core.designsystem.calendar.grid.components

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class GridSegmentsTest {
    @Test
    fun anEventOverMidnightIsCutAtEachDaysEdge() {
        val night = block(LocalDateTime(2026, 10, 13, 22, 0), LocalDateTime(2026, 10, 15, 2, 30))

        val days = listOf(13, 14, 15).map { minutes(night, LocalDate(2026, 10, it)) }

        assertEquals(listOf(listOf(1320 to 1440), listOf(0 to 1440), listOf(0 to 150)), days)
    }

    @Test
    fun anEventThatEndsAtMidnightIsNotOnTheNextDay() =
        assertEquals(emptyList(), minutes(timed(1380, DAY_MINUTES), LocalDate(2026, 10, 15)))

    @Test
    fun anEventWithoutALengthStaysOnItsDayAndIsDrawnTallEnough() {
        val noon = listOf(timed(720, 720)).segmentsOn(WEDNESDAY).single()
        val midnight = listOf(timed(0, 0)).segmentsOn(WEDNESDAY).single()

        assertEquals(720 to 750, noon.drawn.start to noon.drawn.end)
        assertEquals(0 to 30, midnight.drawn.start to midnight.drawn.end)
    }

    @Test
    fun aShortEventAtTheEndOfTheDayIsDrawnInsideIt() {
        val late = listOf(timed(1435, DAY_MINUTES)).segmentsOn(WEDNESDAY).single()

        assertEquals(1435 to 1440, late.minutes.start to late.minutes.end)
        assertEquals(1410 to 1440, late.drawn.start to late.drawn.end)
    }

    @Test
    fun theDaysTheClocksChangeStillHave24Hours() {
        // Zurich leaves summer time on 25 October 2026 and returns to it on 28 March 2027.
        listOf(LocalDate(2026, 10, 25), LocalDate(2027, 3, 28)).forEach { day ->
            val morning = timed(540, 600, day)
            val whole = timed(0, DAY_MINUTES, day)

            assertEquals(listOf(540 to 600), minutes(morning, day))
            assertEquals(listOf(0 to 1440), minutes(whole, day))
        }
    }

    @Test
    fun wholeDaysAreCutAtTheEdgesOfTheShownDays() {
        val fair = wholeDay("Fair", from = 12, until = 16)
        val trip = wholeDay("Trip", from = 16, until = 20)
        val before = wholeDay("Before", from = 12, until = 14)
        val after = wholeDay("After", from = 17, until = 18)

        val spans = listOf(trip, fair, before, after).wholeDaySpans(THREE_DAYS)

        assertEquals(listOf("Fair 0..1 row 0", "Trip 2..2 row 0"), spans.map(::describe))
    }

    @Test
    fun wholeDaysThatMeetTakeAnotherRowAndFreeOnesShare() {
        val spans =
            listOf(
                wholeDay("Fair", from = 14, until = 16),
                wholeDay("Holiday", from = 15, until = 16),
                wholeDay("Trip", from = 16, until = 17),
            ).wholeDaySpans(THREE_DAYS)

        assertEquals(listOf("Fair 0..1 row 0", "Holiday 1..1 row 1", "Trip 2..2 row 0"), spans.map(::describe))
    }

    @Test
    fun aWholeDayEventIsNotPlacedAmongTheHours() {
        val fair = wholeDay("Fair", from = 14, until = 15)

        assertEquals(1, listOf(fair).wholeDaySpans(listOf(WEDNESDAY)).size)
    }

    private fun minutes(
        block: GridBlock,
        day: LocalDate,
    ) = listOf(block).segmentsOn(day).map { it.minutes.start to it.minutes.end }

    /** A whole-day block over October's days [from] until the midnight that starts [until]. */
    private fun wholeDay(
        title: String,
        from: Int,
        until: Int,
    ) = block(LocalDateTime(2026, 10, from, 0, 0), LocalDateTime(2026, 10, until, 0, 0), title, wholeDay = true)

    private fun describe(span: WholeDaySpan) = "${span.block.title} ${span.first}..${span.last} row ${span.row}"
}
