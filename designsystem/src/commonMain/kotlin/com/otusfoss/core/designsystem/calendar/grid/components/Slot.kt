package com.otusfoss.core.designsystem.calendar.grid.components

import com.otusfoss.core.designsystem.shared.day.components.placeBlocks
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens

/** Where a [segment] stands across its day's column: [left] and [width] as shares of it. */
internal class Slot(
    val segment: Segment,
    val left: Float,
    val width: Float,
)

/**
 * Where each of a day's [segments] stands, earlier ones first, so later ones are drawn on top. Inset,
 * those that start less than [sharedStart] minutes after the one before stand side by side.
 */
internal fun placeSegments(
    segments: List<Segment>,
    overlap: Overlap,
    sharedStart: Int = TimeGridTokens.SHARED_START_MINUTES,
): List<Slot> =
    when (overlap) {
        Overlap.Beside -> besideSlots(segments)
        Overlap.Inset -> insetSlots(segments, sharedStart)
    }

private fun besideSlots(segments: List<Segment>): List<Slot> =
    placeBlocks(segments, TimeGridTokens.LEAST_MINUTES) { it.drawn }
        .sortedBy { it.block.drawn.start }
        .map { Slot(it.block, it.column.toFloat() / it.columns, 1f / it.columns) }

private fun insetSlots(
    segments: List<Segment>,
    sharedStart: Int,
): List<Slot> {
    val placed = mutableListOf<Slot>()
    // Each placed block's end and how far in it is.
    val levels = mutableListOf<Pair<Int, Int>>()
    segments.sharingStarts(sharedStart).forEach { together ->
        val start = together.first().drawn.start
        val level =
            levels
                .filter { (end, _) -> end > start }
                .maxOfOrNull { (_, level) -> level + 1 }
                ?.coerceAtMost(TimeGridTokens.MOST_INSETS)
                ?: 0
        val indent = level * TimeGridTokens.INSET
        // A long run of near starts takes a column again once its event has ended.
        placed +=
            placeBlocks(together, TimeGridTokens.LEAST_MINUTES) { it.drawn }.map {
                val width = (1f - indent) / it.columns
                Slot(it.block, indent + width * it.column, width)
            }
        together.forEach { levels += it.drawn.end to level }
    }
    return placed
}

/**
 * The segments in order of their start, longer first, split into runs in which each starts within
 * [sharedStart] minutes of the one before, whose title it would cover.
 */
private fun List<Segment>.sharingStarts(sharedStart: Int): List<List<Segment>> {
    val runs = mutableListOf<MutableList<Segment>>()
    sortedWith(compareBy({ it.drawn.start }, { -it.drawn.end })).forEach { segment ->
        val run = runs.lastOrNull()
        val latest = run?.last()?.drawn?.start
        if (latest == null || segment.drawn.start - latest >= sharedStart) {
            runs += mutableListOf(segment)
        } else {
            run += segment
        }
    }
    return runs
}
