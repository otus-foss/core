package com.otusfoss.core.designsystem.calendar.month.elements

import com.otusfoss.core.designsystem.calendar.month.event
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Where a week's events stand at rest and in the open month. The week is 21 to 27 December 2026. */
class WeekLayoutTest {
    private val week = List(7) { LocalDate(2026, 12, 21 + it) }
    private val pto = event("PTO", FolderColor.Red, 21..32, joined = true)
    private val trip = event("Trip", FolderColor.Green, 22..23, joined = true)
    private val visit = event("Visit", FolderColor.Blue, 22..24, joined = true)
    private val lunch = event("Lunch", FolderColor.Green, 25..25)

    private fun places(
        vararg events: DateEvent,
        rows: Int = 6,
    ) = weekPlaces(week, events.toList(), rows)

    private fun WeekPlaces.of(event: DateEvent) = places.filter { it.event == event }

    @Test
    fun theLongestEventStandsOnTopInOneRowOverItsWeek() {
        val week = places(trip, visit, pto)

        assertEquals(0, week.of(pto).single().row)
        assertEquals(0..6, week.of(pto).single().columns)
        assertEquals(1, week.of(visit).single().row)
        assertEquals(1..3, week.of(visit).single().columns)
    }

    @Test
    fun aLineRunsOnWhereItsEventDoes() {
        val here = places(pto).of(pto).single()
        assertFalse(here.startsBefore)
        assertTrue(here.endsAfter)

        val lastWeek = week.map { it.plus(7, DateTimeUnit.DAY) }
        val next = weekPlaces(lastWeek, listOf(pto), 6).of(pto).single()
        assertTrue(next.startsBefore)
        assertFalse(next.endsAfter)
        assertEquals(0..4, next.columns)
    }

    @Test
    fun aThirdLineIsADotOnEachOfItsDaysAndOneBar() {
        val shapes = places(pto, visit, trip).of(trip)

        val dots = setOf<RestPlace?>(RestPlace.Dot(2, 1, 0, 1), RestPlace.Dot(2, 2, 0, 1))
        assertEquals(dots, shapes.map { it.rest }.toSet())
        assertEquals(1, shapes.count { it.stays })
        assertTrue(shapes.all { it.row == 2 && it.columns == 1..2 })
    }

    @Test
    fun dotsStandUnderALineAndOtherwiseWhereTheyDid() {
        assertEquals(RestPlace.Dot(1, 4, 0, 1), places(pto, lunch).of(lunch).single().rest)
        assertEquals(RestPlace.Dot(0, 4, 0, 1), places(trip, lunch).of(lunch).single().rest)
    }

    @Test
    fun eventsOfACalendarShareItsDotAndTheFirstOneShows() {
        val dinner = event("Dinner", FolderColor.Green, 25..25)
        val call = event("Call", FolderColor.Blue, 25..25)
        val week = places(lunch, dinner, call)

        assertEquals(RestPlace.Dot(0, 4, 0, 2), week.of(lunch).single().rest)
        assertEquals(week.of(lunch).single().rest, week.of(dinner).single().rest)
        assertEquals(RestPlace.Dot(0, 4, 1, 2), week.of(call).single().rest)
        assertTrue(week.of(lunch).single().leads)
        assertFalse(week.of(dinner).single().leads)
        assertEquals(listOf(lunch, dinner, call), week.events[4])
    }

    @Test
    fun aFourthCalendarComesOutOfTheThirdDot() {
        val calls = FolderColor.entries.take(4).map { event("Call", it, 25..25) }
        val dots = calls.map { places(*calls.toTypedArray()).of(it).single() }

        assertEquals(listOf(0, 1, 2, 2), dots.map { (it.rest as RestPlace.Dot).index })
        assertEquals(listOf(true, true, true, false), dots.map { it.leads })
    }

    @Test
    fun aDeclinedEventDoesNotShowAtRestAndComesFromThere() {
        val declined = lunch.copy(declined = true)
        val alone = places(pto.copy(declined = true), declined)
        assertTrue(alone.places.none { it.leads })
        assertTrue(alone.places.all { it.stays })
        assertEquals(RestPlace.Dot(0, 4, 0, 1), alone.of(declined).single().rest)

        assertEquals(RestPlace.Dot(1, 4, 0, 1), places(pto, declined).of(declined).single().rest)
    }

    @Test
    fun aDayListsItsLinesFirst() {
        assertEquals(listOf(pto, lunch), places(lunch, pto).events[4])
    }

    @Test
    fun aShorterEventTakesTheRowAboveThatIsFreeOnItsDay() {
        assertEquals(0, places(trip, lunch).of(lunch).single().row)
        assertNull(places(trip).events[4].firstOrNull())
    }

    @Test
    fun anEventTooDeepOnOneDayStillStandsOnItsOtherDays() {
        val first = event("First", FolderColor.Red, 18..22, joined = true)
        val spill = event("Spill", FolderColor.Green, 22..24, joined = true)

        val shapes = places(first, spill, rows = 1).of(spill).sortedBy { it.columns.first }

        // The two free days that follow the full one stay together.
        assertEquals(listOf(1..1, 2..3), shapes.map { it.columns })
        assertEquals(listOf(false, true), shapes.map { it.stays })
        assertEquals(listOf(true, false), shapes.map { it.endsAfter })
        assertEquals(listOf(false, true), shapes.map { it.startsBefore })
        // At rest both parts stand in the one line the event had.
        assertEquals(1, shapes.map { it.rest }.toSet().size)
    }

    @Test
    fun aDayLeavesOutWhatDoesNotFit() {
        val calls = List(5) { event("Call $it", FolderColor.Blue, 25..25) }

        assertEquals(4, places(*calls.toTypedArray(), rows = 4).places.count { it.stays })
    }
}
