package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens

/**
 * Where the twelve months of a year are, in pixels, and how the [month] grid shrinks into its
 * place among them. The year behaves as one sheet: [place] shows it magnified at 0, so that the
 * [current] month's days lie exactly on the month grid's, and at its own size at 1.
 */
internal class YearGeometry(
    density: Density,
    private val month: DateGeometry,
    val current: Int,
    height: Float,
    private val titleLine: Dp,
) : Density by density {
    private val side = DateRoomTokens.yearSideInset.toPx()
    private val gap = DateRoomTokens.yearColumnGap.toPx()
    private val top = DateRoomTokens.yearTop.toPx()
    private val inset = DateRoomTokens.miniInset.toPx()
    val blockWidth: Float =
        (month.width - side * 2 - gap * (DateRoomTokens.YEAR_COLUMNS - 1)) / DateRoomTokens.YEAR_COLUMNS
    val cellWidth: Float = (blockWidth - inset * 2) / CalendarTokens.DAYS_PER_WEEK
    val titleWidth: Float = blockWidth - DateRoomTokens.miniTitleInset.toPx()
    private val daysTop = DateRoomTokens.miniTitleTop.toPx() + titleLine.toPx() + DateRoomTokens.miniTitleGap.toPx()
    private val bottom = DateRoomTokens.miniBottom.toPx()
    private val room = (height - top) / DateRoomTokens.YEAR_ROWS - daysTop - bottom

    /** A mini day's height, which a short window squeezes so all four rows of months fit. */
    val dayHeight: Float =
        minOf(
            DateRoomTokens.miniDayHeight.toPx(),
            room / DateRoomTokens.MONTH_ROWS,
        ).coerceAtLeast(1f)
    private val blockHeight = daysTop + dayHeight * DateRoomTokens.MONTH_ROWS + bottom
    private val rowPitch = (height - top - blockHeight) / (DateRoomTokens.YEAR_ROWS - 1)

    private fun origin(index: Int): Offset =
        Offset(
            side + (index % DateRoomTokens.YEAR_COLUMNS) * (blockWidth + gap),
            top + (index / DateRoomTokens.YEAR_COLUMNS) * rowPitch,
        )

    /** The middle of a day of the month at [index], unmirrored. */
    fun day(
        index: Int,
        column: Float,
        row: Int,
    ): Offset = origin(index) + Offset(inset + cellWidth * (column + HALF), daysTop + dayHeight * (row + HALF))

    /** The middle of a title [width] wide and a line tall, unmirrored. */
    fun title(
        index: Int,
        width: Float,
    ): Offset =
        origin(index) +
            Offset(
                DateRoomTokens.miniTitleInset.toPx() + width / 2,
                DateRoomTokens.miniTitleTop.toPx() + titleLine.toPx() / 2,
            )

    /** The whole block of the month at [index], mirrored. */
    fun block(index: Int): Rect {
        val at = origin(index)
        return month.mirror(Rect(at.x, at.y, at.x + blockWidth, at.y + blockHeight))
    }

    /** [point] of the year, mirrored, at [shrunk] from 0, over the month grid, to 1, in the year. */
    fun place(
        point: Offset,
        shrunk: Float,
    ): Offset {
        val anchor = day(current, 0f, 0)
        val x = month.center(0f) + (point.x - anchor.x) * month.columnWidth / cellWidth
        val y = month.monthNumber(0) + (point.y - anchor.y) * month.pitch / dayHeight
        return Offset(month.mirror(lerp(x, point.x, shrunk)), lerp(y, point.y, shrunk))
    }

    private companion object {
        const val HALF = 0.5f
    }
}
