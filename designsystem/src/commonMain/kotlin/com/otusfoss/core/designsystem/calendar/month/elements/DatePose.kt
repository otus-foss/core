package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.geometry.Offset

/**
 * How far a page is open: [open] from 0, the week strip, to 1, the month, and [shrunk] from 0 to 1,
 * the month's place in the year. From the month it opens the other way too, by the share its [grid]
 * is [named][DateGeometry.named]. The [selectionStart] is the selected days' first, in epoch days,
 * between two while the selection moves.
 */
internal class DatePose(
    val grid: DateGeometry,
    val year: YearGeometry,
    val open: Float,
    val shrunk: Float,
    val selectionStart: Float,
) {
    /** The middle of the number in [column], which may be fractional, of the month's [row]. */
    fun cell(
        row: Int,
        column: Float,
    ): Offset =
        if (shrunk > 0f) {
            year.place(year.day(year.current, column, row), shrunk)
        } else {
            Offset(grid.x(column), grid.numberCenter(row, open))
        }
}
