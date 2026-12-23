package com.otusfoss.core.designsystem.mail.read.components

import com.otusfoss.core.designsystem.theme.colors.FolderColor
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
    fun aShortBlockTakesTheRoomItIsDrawnIn() = assertEquals(listOf("0/2", "1/2"), places(0 to 5, 10 to 60))

    @Test
    fun theLongerOfTwoThatStartTogetherComesFirst() =
        assertEquals(listOf(90, 30), placeBlocks(listOf(block(0, 30), block(0, 90)), MIN).map { it.block.end })

    private fun places(vararg times: Pair<Int, Int>) =
        placeBlocks(times.map { (start, end) -> block(start, end) }, MIN).map { "${it.column}/${it.columns}" }

    private fun block(
        start: Int,
        end: Int,
    ) = DayBlock("", detail = null, time = "", start, end, FolderColor.Default)

    private companion object {
        const val MIN = 20
    }
}
