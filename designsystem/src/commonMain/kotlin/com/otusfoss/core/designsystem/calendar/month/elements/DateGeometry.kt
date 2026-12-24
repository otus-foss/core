package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens

/**
 * Where each part of a week that opens into its month is, in pixels, at [m] from 0, the week
 * strip, to 1, the month grid. The scene's focus row is the week the strip shows: it travels to its
 * place in the month, and the other weeks stay a row apart from it, so they open around it. The month
 * grid itself opens too, by the share it is [named], until its weeks have room for their events' names.
 * Positions mirror across [width] when [rtl].
 */
internal class DateGeometry(
    density: Density,
    scene: DateScene,
    val width: Float,
    val rtl: Boolean,
    side: Dp,
    top: Dp,
    val named: Float,
) : Density by density {
    private val sizes = scene.sizes
    private val focusRow = scene.focusRow
    val side: Float = density.daySide(width, side)
    private val top: Float = top.toPx()
    val columnWidth: Float = (width - this.side * 2) / CalendarTokens.DAYS_PER_WEEK
    val pitch: Float = lerp(sizes.pitch.toPx(), scene.namedPitch.toPx(), named)
    private val rowGap: Float = DateRoomTokens.rowGap.toPx()
    private val letter = sizes.letter.toPx()
    private val number = sizes.number.toPx()
    private val mark = DateRoomTokens.dotSize.toPx()
    private val stripTop = DateRoomTokens.stripTop.toPx()
    private val stripLetter = stripTop + DateRoomTokens.stripFillTop.toPx() + letter / 2
    private val stripNumber = stripLetter + letter / 2 + DateRoomTokens.stripLetterGap.toPx() + number / 2
    private val rowsTop = this.top + letter + DateRoomTokens.weekdaysGap.toPx()
    private val rowNumber = lerp(sizes.rowNumber.toPx(), DateRoomTokens.barsNumberTop.toPx() + number / 2, named)
    private val rowFill = lerp(sizes.row.toPx(), DateRoomTokens.barsNumberTop.toPx() * 2 + number, named)
    private val stripMarks = number / 2 + DateRoomTokens.stripDotGap.toPx() + mark / 2
    private val monthMarks = number / 2 + DateRoomTokens.rowDotGap.toPx() + mark / 2
    private val markPitch = mark + DateRoomTokens.markGap.toPx()

    /** How far from the middle of its first and last day a line ends, as a share of a column. */
    val lineReach: Float =
        (minOf(columnWidth, DateRoomTokens.columnMaxWidth.toPx()) / 2 - DateRoomTokens.lineInset.toPx()) / columnWidth

    /** The middle of [column], which may be fractional while the selection moves, unmirrored. */
    fun center(column: Float): Float = side + columnWidth * (column + HALF)

    fun x(column: Float): Float = mirror(center(column))

    fun letterCenter(m: Float): Float = lerp(stripLetter, top + letter / 2, m)

    fun numberCenter(
        row: Int,
        m: Float,
    ): Float = lerp(stripNumber, rowsTop + focusRow * pitch + rowNumber, m) + (row - focusRow) * pitch

    /** From the middle of a number down to the middle of the [mark]th line or row of dots under it. */
    fun markDrop(
        mark: Int,
        m: Float,
    ): Float = lerp(stripMarks, monthMarks, m) + mark * markPitch

    /** How much of [row] shows below the weekday letters and above [bottom]. */
    fun revealed(
        row: Int,
        m: Float,
        bottom: Float,
    ): Float {
        if (row == focusRow) return 1f
        val start = numberCenter(row, m) - number / 2
        val end = numberCenter(row, m) + markDrop(0, m) + mark / 2
        return ((minOf(end, bottom) - maxOf(start, letterCenter(m) + letter / 2)) / (end - start)).coerceIn(0f, 1f)
    }

    /** The fill behind the columns [first] to [last] of [row], unmirrored. */
    fun fill(
        row: Int,
        first: Float,
        last: Float,
        m: Float,
    ): Rect {
        val inset = DateRoomTokens.fillInset.toPx()
        val wide = minOf(columnWidth - inset * 2, DateRoomTokens.fillMaxWidth.toPx())
        val y = rowTop(row, m)
        val height = lerp(sizes.stripFill.toPx(), rowFill, m)
        return Rect(center(first) - wide / 2, y, center(last) + wide / 2, y + height)
    }

    /** All of a day's place, out to halfway to the weeks around it. */
    fun day(
        row: Int,
        column: Float,
        m: Float,
    ): Rect {
        val y = rowTop(row, m) - rowGap / 2
        val height = lerp(sizes.stripFill.toPx() + rowGap, pitch, m)
        return Rect(x(column) - columnWidth / 2, y, x(column) + columnWidth / 2, y + height)
    }

    /** The [bar]th row of bars under the days in [columns] of [row] in the open month, mirrored. */
    fun bar(
        row: Int,
        bar: Int,
        columns: IntRange,
    ): Rect {
        val y = rowsTop + row * pitch + (sizes.barsTop + (sizes.bar + DateRoomTokens.barGap) * bar).toPx()
        return mirror(Rect(center(columns.first - HALF), y, center(columns.last + HALF), y + sizes.bar.toPx()))
    }

    private fun rowTop(
        row: Int,
        m: Float,
    ): Float = lerp(stripTop, rowsTop + focusRow * pitch, m) + (row - focusRow) * pitch

    private companion object {
        const val HALF = 0.5f
    }
}

internal fun DateGeometry.mirror(x: Float): Float = if (rtl) width - x else x

internal fun DateGeometry.mirror(rect: Rect): Rect =
    if (rtl) Rect(width - rect.right, rect.top, width - rect.left, rect.bottom) else rect
