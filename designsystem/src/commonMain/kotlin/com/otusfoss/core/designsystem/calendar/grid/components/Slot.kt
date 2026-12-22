package com.otusfoss.core.designsystem.calendar.grid.components

import com.otusfoss.core.designsystem.shared.day.components.placeBlocks
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens

/** Where a [segment] stands across its day's column: [left] and [width] as shares of it. */
internal class Slot(
    val segment: Segment,
    val left: Float,
    val width: Float,
)

/** Where each of a day's [segments] stands, earlier ones first, so later ones are drawn on top. */
internal fun placeSegments(
    segments: List<Segment>,
    overlap: Overlap,
): List<Slot> =
    when (overlap) {
        Overlap.Beside -> besideSlots(segments)
        Overlap.Inset -> insetSlots(segments)
    }

private fun besideSlots(segments: List<Segment>): List<Slot> =
    placeBlocks(segments, TimeGridTokens.LEAST_MINUTES) { it.drawn }
        .sortedBy { it.block.drawn.start }
        .map { Slot(it.block, it.column.toFloat() / it.columns, 1f / it.columns) }

private fun insetSlots(segments: List<Segment>): List<Slot> {
    val placed = mutableListOf<Slot>()
    // Each placed block's end and how far in it is.
    val levels = mutableListOf<Pair<Int, Int>>()
    segments.sharingStarts().forEach { together ->
        val start = together.first().drawn.start
        val level =
            levels
                .filter { (end, _) -> end > start }
                .maxOfOrNull { (_, level) -> level + 1 }
                ?.coerceAtMost(TimeGridTokens.MOST_INSETS)
                ?: 0
        val indent = level * TimeGridTokens.INSET
        val width = (1f - indent) / together.size
        together.forEachIndexed { index, segment -> placed += Slot(segment, indent + width * index, width) }
        together.forEach { levels += it.drawn.end to level }
    }
    return placed
}

/**
 * The segments in order of their start, longer first, split into runs that start within
 * [SHARED_START_MINUTES][TimeGridTokens.SHARED_START_MINUTES] of the run's first.
 */
private fun List<Segment>.sharingStarts(): List<List<Segment>> {
    val runs = mutableListOf<MutableList<Segment>>()
    sortedWith(compareBy({ it.drawn.start }, { -it.drawn.end })).forEach { segment ->
        val run = runs.lastOrNull()
        val first = run?.first()?.drawn?.start
        if (first == null || segment.drawn.start - first >= TimeGridTokens.SHARED_START_MINUTES) {
            runs += mutableListOf(segment)
        } else {
            run += segment
        }
    }
    return runs
}
