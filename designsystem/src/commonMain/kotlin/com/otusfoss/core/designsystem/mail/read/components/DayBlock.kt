package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Immutable
import com.otusfoss.core.designsystem.theme.colors.FolderColor

/**
 * An event in a day, from [start] to [end] in minutes after midnight. [time] says the same in
 * words, for screen readers. A [proposed] one is not in the calendar yet, so only its outline shows.
 */
@Immutable
public class DayBlock(
    public val title: String,
    public val detail: String?,
    public val time: String,
    public val start: Int,
    public val end: Int,
    public val color: FolderColor,
    public val proposed: Boolean = false,
)

/**
 * The day around an [invite], which the view centers on, with the [others] in it, and
 * how an hour from 0 to 23 is written, as [hourLabel].
 */
@Immutable
public class InviteDay(
    public val invite: DayBlock,
    public val others: List<DayBlock>,
    public val hourLabel: (Int) -> String,
)

/** A [block] in one of the [columns] its overlapping group shares. */
internal class PlacedBlock(
    val block: DayBlock,
    val column: Int,
    val columns: Int,
)

/**
 * Puts [blocks] that overlap side by side: each takes the first column that is free by its start,
 * and every block of an overlapping group is as wide as the group's columns allow. A block counts
 * as at least [minMinutes] long, as tall as it is drawn.
 */
internal fun placeBlocks(
    blocks: List<DayBlock>,
    minMinutes: Int,
): List<PlacedBlock> {
    val placed = mutableListOf<PlacedBlock>()
    val group = mutableListOf<Pair<DayBlock, Int>>()
    // Where each column of the current group is free again.
    val ends = mutableListOf<Int>()

    fun close() {
        placed += group.map { (block, column) -> PlacedBlock(block, column, ends.size) }
        group.clear()
        ends.clear()
    }
    blocks.sortedWith(compareBy({ it.start }, { -it.end })).forEach { block ->
        if (ends.isNotEmpty() && ends.max() <= block.start) close()
        val end = maxOf(block.end, block.start + minMinutes)
        val free = ends.indexOfFirst { it <= block.start }
        val column = if (free >= 0) free else ends.size
        if (free >= 0) ends[free] = end else ends += end
        group += block to column
    }
    close()
    return placed
}
