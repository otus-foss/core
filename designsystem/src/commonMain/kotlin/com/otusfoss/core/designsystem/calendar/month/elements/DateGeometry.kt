package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens

/**
 * Where each part of a week that opens into its month is, in pixels, at [m] from 0, the week
 * strip, to 1, the month grid. The [focusRow] is the week the strip shows: it travels to its place
 * in the month, and the other weeks stay a row apart from it, so they open around it. Positions
 * mirror across [width] when [rtl].
 */
internal class DateGeometry(
    density: Density,
    private val sizes: DateSizes,
    val width: Float,
    private val rtl: Boolean,
    side: Dp,
    top: Dp,
    private val focusRow: Int,
) : Density by density {
    val side: Float = density.daySide(width, side)
    private val top: Float = top.toPx()
    val columnWidth: Float = (width - this.side * 2) / CalendarTokens.DAYS_PER_WEEK
    val pitch: Float = sizes.pitch.toPx()
    val rowGap: Float = DateRoomTokens.rowGap.toPx()
    private val letter = sizes.letter.toPx()
    private val number = sizes.number.toPx()
    private val dot = DateRoomTokens.dotSize.toPx()
    private val stripTop = DateRoomTokens.stripTop.toPx()
    private val stripLetter = stripTop + DateRoomTokens.stripFillTop.toPx() + letter / 2
    private val stripNumber = stripLetter + letter / 2 + DateRoomTokens.stripLetterGap.toPx() + number / 2
    private val rowsTop = this.top + letter + DateRoomTokens.weekdaysGap.toPx()
    private val rowNumber = DateRoomTokens.rowNumberTop.toPx() + number / 2
    val stripDotDrop: Float = number / 2 + DateRoomTokens.stripDotGap.toPx() + dot / 2
    val monthDotDrop: Float = number / 2 + DateRoomTokens.rowDotGap.toPx() + dot / 2

    /** The middle of the month grid's [row]th number. */
    fun monthNumber(row: Int): Float = rowsTop + row * pitch + rowNumber

    /** The middle of [column], which may be fractional while the selection moves, unmirrored. */
    fun center(column: Float): Float = side + columnWidth * (column + HALF)

    fun x(column: Float): Float = mirror(center(column))

    fun mirror(x: Float): Float = if (rtl) width - x else x

    fun mirror(rect: Rect): Rect = if (rtl) Rect(width - rect.right, rect.top, width - rect.left, rect.bottom) else rect

    fun letterCenter(m: Float): Float = lerp(stripLetter, top + letter / 2, m)

    fun numberCenter(
        row: Int,
        m: Float,
    ): Float = lerp(stripNumber, monthNumber(focusRow), m) + (row - focusRow) * pitch

    fun dotDrop(m: Float): Float = lerp(stripDotDrop, monthDotDrop, m)

    /** How much of [row] shows below the weekday letters and above [bottom]. */
    fun revealed(
        row: Int,
        m: Float,
        bottom: Float,
    ): Float {
        if (row == focusRow) return 1f
        val start = numberCenter(row, m) - number / 2
        val end = numberCenter(row, m) + dotDrop(m) + dot / 2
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
        val y = lerp(stripTop, rowsTop + focusRow * pitch, m) + (row - focusRow) * pitch
        val height = lerp(sizes.stripFill.toPx(), sizes.row.toPx(), m)
        return Rect(center(first) - wide / 2, y, center(last) + wide / 2, y + height)
    }

    private companion object {
        const val HALF = 0.5f
    }
}
