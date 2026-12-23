package com.otusfoss.core.designsystem.calendar.grid.components

import com.otusfoss.core.designsystem.shared.day.components.DayMinutes
import kotlin.test.Test
import kotlin.test.assertEquals

class FreeTimesTest {
    @Test
    fun theFreeTimesAreTheStretchesNothingCovers() =
        assertEquals(
            listOf("Free until 09:30", "Free, 11:00 to 12:00", "Free from 13:00"),
            free(570 to 660, 600 to 630, 720 to 780),
        )

    @Test
    fun anEmptyDayIsFreeAllDay() = assertEquals(listOf("Free all day"), free())

    @Test
    fun aGapShorterThanAQuarterHourIsNotOffered() =
        assertEquals(listOf("Free until 09:00", "Free from 11:00"), free(540 to 600, 610 to 660))

    @Test
    fun anEventInFreeTimeStartsInTheMorningWhereItCan() {
        val starts =
            listOf(0 to 1440, 0 to 510, 720 to 780, 480 to 540, 601 to 700).map { (from, until) ->
                clock(startIn(DayMinutes(from, until)))
            }

        assertEquals(listOf("09:00", "07:30", "12:00", "08:00", "10:15"), starts)
    }

    private fun free(vararg times: Pair<Int, Int>) =
        freeTimes(times.map { (start, end) -> timed(start, end) }.segmentsOn(WEDNESDAY)).map(::freeLabel)
}
