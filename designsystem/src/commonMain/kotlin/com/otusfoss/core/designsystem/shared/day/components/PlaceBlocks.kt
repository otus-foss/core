package com.otusfoss.core.designsystem.shared.day.components

/** A block's time within one day, in minutes after midnight. */
internal data class DayMinutes(
    val start: Int,
    val end: Int,
)

/** A [block] in one of the [columns] its overlapping group shares. */
internal class PlacedBlock<T>(
    val block: T,
    val column: Int,
    val columns: Int,
)

/**
 * Puts [blocks] that overlap side by side: each takes the first column that is free by its start,
 * and every block of an overlapping group, however long the chain that joins it, is as wide as the
 * group's columns allow. A block counts as at least [minMinutes] long, as tall as it is drawn.
 */
internal fun <T> placeBlocks(
    blocks: List<T>,
    minMinutes: Int,
    minutes: (T) -> DayMinutes,
): List<PlacedBlock<T>> {
    val placed = mutableListOf<PlacedBlock<T>>()
    val group = mutableListOf<Pair<T, Int>>()
    // Where each column of the current group is free again.
    val ends = mutableListOf<Int>()

    fun close() {
        placed += group.map { (block, column) -> PlacedBlock(block, column, ends.size) }
        group.clear()
        ends.clear()
    }
    blocks.sortedWith(compareBy({ minutes(it).start }, { -minutes(it).end })).forEach { block ->
        val (start, stop) = minutes(block)
        if (ends.isNotEmpty() && ends.max() <= start) close()
        val end = maxOf(stop, start + minMinutes)
        val free = ends.indexOfFirst { it <= start }
        val column = if (free >= 0) free else ends.size
        if (free >= 0) ends[free] = end else ends += end
        group += block to column
    }
    close()
    return placed
}
