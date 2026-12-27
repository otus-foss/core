package com.otusfoss.core.designsystem.calendar.grid.components

import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SlotTest {
    @Test
    fun besideGivesAChainOfOverlapsOneWidth() =
        // A meets B and B meets C, while A and C do not.
        assertEquals(listOf("0+50", "50+50", "0+50"), beside(600 to 660, 630 to 720, 690 to 750))

    @Test
    fun besideSplitsThreeAtOnceIntoThirds() = assertEquals(listOf("0+33", "33+33", "67+33"), beside(*EQUAL))

    @Test
    fun besideKeepsAShortEventsRoomFree() = assertEquals(listOf("0+50", "50+50"), beside(600 to 605, 620 to 700))

    @Test
    fun besideGivesBackToBackEventsTheWholeWidth() =
        assertEquals(listOf("0+100", "0+100"), beside(600 to 660, 660 to 720))

    @Test
    fun insetMovesALaterOverlapIn() = assertEquals(listOf("0+100", "12+88"), inset(660 to 720, 675 to 715))

    @Test
    fun insetStepsFurtherForEachEventItLiesOn() =
        assertEquals(listOf("0+100", "12+88", "24+76"), inset(540 to 720, 600 to 700, 660 to 690))

    @Test
    fun insetStepsBackOnceTheEventsUnderItEnded() =
        assertEquals(listOf("0+100", "12+88", "12+88"), inset(540 to 720, 570 to 600, 660 to 690))

    @Test
    fun insetStandsEventsThatStartTogetherSideBySide() = assertEquals(listOf("0+33", "33+33", "67+33"), inset(*EQUAL))

    @Test
    fun insetStandsNearStartsSideBySideAndLaterOnesOnThem() =
        assertEquals(listOf("0+50", "50+50", "12+88"), inset(600 to 720, 610 to 700, 660 to 700))

    @Test
    fun insetKeepsEveryTitleInSightWhereStartsFollowClosely() =
        assertEquals(listOf("0+33", "33+33", "67+33"), inset(540 to 600, 555 to 615, 560 to 620, sharedStart = 17))

    @Test
    fun insetTakesAColumnAgainInALongRunOfNearStarts() {
        val quarters = arrayOf(540 to 555, 555 to 570, 570 to 585, 585 to 600)

        assertEquals(listOf("0+50", "50+50", "0+50", "50+50"), inset(*quarters, sharedStart = 17))
    }

    @Test
    fun insetDrawsOneInsideAnotherOnTop() {
        val slots = placeSegments(segments(690 to 700, 600 to 800), Overlap.Inset)

        assertEquals(listOf(600, 690), slots.map { it.segment.minutes.start })
    }

    @Test
    fun aDayOfSixtyEventsKeepsEachInsideItsColumn() {
        val times = (0 until 60).map { it * 20 to it * 20 + 90 }.toTypedArray()

        Overlap.entries.forEach { overlap ->
            val slots = placeSegments(segments(*times), overlap)

            assertEquals(60, slots.size)
            assertTrue(slots.all { it.width > 0f && it.left >= 0f && it.left + it.width <= 1.001f }, "$overlap")
        }
    }

    private fun beside(vararg times: Pair<Int, Int>) = placed(Overlap.Beside, times)

    private fun inset(
        vararg times: Pair<Int, Int>,
        sharedStart: Int = TimeGridTokens.SHARED_START_MINUTES,
    ) = placed(Overlap.Inset, times, sharedStart)

    private fun placed(
        overlap: Overlap,
        times: Array<out Pair<Int, Int>>,
        sharedStart: Int = TimeGridTokens.SHARED_START_MINUTES,
    ) = placeSegments(segments(*times), overlap, sharedStart).map { "${percent(it.left)}+${percent(it.width)}" }

    private fun segments(vararg times: Pair<Int, Int>) =
        times.map { (start, end) -> timed(start, end) }.segmentsOn(WEDNESDAY)

    private fun percent(share: Float) = (share * 100).roundToInt()

    private companion object {
        val EQUAL = arrayOf(600 to 660, 600 to 660, 600 to 660)
    }
}
