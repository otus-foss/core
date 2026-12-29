package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens

/**
 * Where [place] of the month's [row] is, mirrored: its line or dot under the numbers, its bar in the
 * open month, or as far between the two as the month is open. One that does not stay heads for the
 * last of [barRows].
 */
internal fun DatePose.eventRect(
    place: EventPlace,
    row: Int,
    barRows: Int,
): Rect {
    val bar = openBar(row, place.row.coerceIn(0, (barRows - 1).coerceAtLeast(0)), place.columns)
    val ends =
        when (val rest = place.rest) {
            is RestPlace.Line -> lineEnds(place, row)
            is RestPlace.Dot -> dotEnds(rest, row)
        }
    return grownInto(bar, ends, row, place.rest.row)
}

/** Where the last of [barRows] is on a day of the month's [row], as far out of the dot [from] as the bars above it. */
internal fun DatePose.lastBarRect(
    from: RestPlace.Dot,
    row: Int,
    barRows: Int,
): Rect = grownInto(openBar(row, barRows - 1, from.column..from.column), dotEnds(from, row), row, from.row)

private fun DatePose.openBar(
    row: Int,
    bar: Int,
    columns: IntRange,
): Rect =
    with(grid) {
        val gap = DateRoomTokens.barGap.toPx() / 2
        bar(row, bar, columns).let { Rect(it.left + gap, it.top, it.right - gap, it.bottom) }
    }

/** What is between [ends] in the [mark]th row at rest, as far on its way into [bar] as the month is open. */
private fun DatePose.grownInto(
    bar: Rect,
    ends: Pair<Float, Float>,
    row: Int,
    mark: Int,
): Rect {
    val middle = markCenter(row, mark)
    val half = with(grid) { DateRoomTokens.dotSize.toPx() } / 2
    val rest = Rect(ends.first, middle - half, ends.second, middle + half)
    if (grid.named == 0f) return rest
    val between = lerp(rest, bar, grid.named)
    // The height follows late, so the bars of a full day are clear of each other before their names show.
    val height = lerp(rest.height, bar.height, grid.named * grid.named)
    return Rect(between.left, between.center.y - height / 2, between.right, between.center.y + height / 2)
}

/** The middle of the [mark]th line or row of dots under a number of the month's [row]. */
private fun DatePose.markCenter(
    row: Int,
    mark: Int,
): Float = cell(row, column = 0f).y + lerp(grid.markDrop(mark, open), year.dayHeight / 2, shrunk)

private fun DatePose.dotEnds(
    dot: RestPlace.Dot,
    row: Int,
): Pair<Float, Float> {
    val size = with(grid) { DateRoomTokens.dotSize.toPx() }
    val pitch = size + with(grid) { DateRoomTokens.dotGap.toPx() }
    // Dots run from the line's start, as the calendars are ordered.
    val offset = (dot.index - (dot.count - 1) / 2f) * pitch
    val center = cell(row, dot.column.toFloat()).x + if (grid.rtl) -offset else offset
    return center - size / 2 to center + size / 2
}

/** The two ends of a line, which runs on to the edge of the grid where its event goes on. */
private fun DatePose.lineEnds(
    place: EventPlace,
    row: Int,
): Pair<Float, Float> {
    val start = place.columns.first - if (place.startsBefore) HALF else grid.lineReach
    val end = place.columns.last + if (place.endsAfter) HALF else grid.lineReach
    val ends = cell(row, start).x to cell(row, end).x
    return if (grid.rtl) ends.second to ends.first else ends
}

private const val HALF = 0.5f
