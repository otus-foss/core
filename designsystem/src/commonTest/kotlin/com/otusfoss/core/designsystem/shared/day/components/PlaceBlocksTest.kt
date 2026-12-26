package com.otusfoss.core.designsystem.shared.day.components

import kotlin.test.Test
import kotlin.test.assertEquals

class PlaceBlocksTest {
    @Test
    fun onlyBlocksThatOverlapShareTheWidth() =
        assertEquals(
            listOf("0/2", "1/2", "0/2", "0/1"),
            places(0 to 60, 30 to 90, 60 to 120, 120 to 180),
        )

    @Test
    fun aChainOfBlocksSharesOneWidth() = assertEquals(listOf("0/2", "1/2", "0/2"), places(0 to 60, 30 to 90, 75 to 120))

    @Test
    fun threeAtOnceTakeAThirdEach() = assertEquals(listOf("0/3", "1/3", "2/3"), places(0 to 60, 0 to 60, 0 to 60))

    @Test
    fun oneInsideAnotherStandsBesideIt() = assertEquals(listOf("0/2", "1/2"), places(0 to 120, 30 to 60))

    @Test
    fun aShortBlockTakesTheRoomItIsDrawnIn() = assertEquals(listOf("0/2", "1/2"), places(0 to 5, 10 to 60))

    @Test
    fun theLongerOfTwoThatStartTogetherComesFirst() =
        assertEquals(listOf(90, 30), placed(listOf(0 to 30, 0 to 90)).map { it.block.end })

    @Test
    fun aDayFullOfBlocksKeepsEveryOne() {
        val times = (0 until 60).map { it * 20 to it * 20 + 45 }

        val placed = placed(times.map { (start, end) -> start to end })

        assertEquals(60, placed.size)
        assertEquals(listOf(3), placed.map { it.columns }.distinct())
    }

    private fun places(vararg times: Pair<Int, Int>) = placed(times.toList()).map { "${it.column}/${it.columns}" }

    private fun placed(times: List<Pair<Int, Int>>) =
        placeBlocks(times.map { (start, end) -> DayMinutes(start, end) }, MIN) { it }

    private companion object {
        const val MIN = 20
    }
}
