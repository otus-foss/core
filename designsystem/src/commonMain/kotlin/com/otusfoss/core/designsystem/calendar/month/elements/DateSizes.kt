package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * The heights the week, the month, and the year come to at the user's text size, from the [letter],
 * the [number], and the [miniTitle] lines' heights, the least legible [miniDay] of the year, and
 * the line of an event's [name] in the open month. The month's rows keep room under the number while
 * they are [dotted].
 */
@Immutable
internal data class DateSizes(
    val letter: Dp,
    val number: Dp,
    val miniTitle: Dp,
    val miniDay: Dp,
    val name: Dp,
    val dotted: Boolean,
) {
    /** A week strip day's fill, around its letter, number, and dots. */
    val stripFill: Dp =
        DateRoomTokens.stripFillTop + letter + DateRoomTokens.stripLetterGap + number +
            DateRoomTokens.stripDotGap + DateRoomTokens.dotSize + DateRoomTokens.stripFillBottom

    /** The room a week strip takes below the header row. */
    val strip: Dp = DateRoomTokens.stripTop + stripFill + DateRoomTokens.stripBottom

    val row: Dp = max(DateRoomTokens.rowHeight, DateRoomTokens.rowNumberTop + number + DateRoomTokens.rowNumberBottom)
    val pitch: Dp = row + DateRoomTokens.rowGap

    /** The middle of a number, from the top of its row. */
    val rowNumber: Dp = if (dotted) DateRoomTokens.rowNumberTop + number / 2 else row / 2

    /** The weekday letters and [rows] weeks. */
    fun grid(rows: Int): Dp = letter + DateRoomTokens.weekdaysGap + pitch * rows - DateRoomTokens.rowGap

    /** From one of [rows] weeks to the next in an open month whose grid, letters included, takes [height]. */
    fun pitchIn(
        height: Dp,
        rows: Int,
    ): Dp = (height - letter - DateRoomTokens.weekdaysGap) / rows

    /** The bar of an event in the open month. */
    val bar: Dp = name + DateRoomTokens.barPadding * 2

    /** The top of an open day's first bar, under its number. */
    val barsTop: Dp = DateRoomTokens.barsNumberTop + number + DateRoomTokens.barNumberGap

    /** How many bars a day has room for in an open month with [pitch] from one week to the next. */
    fun barRows(pitch: Dp): Int = ((pitch - barsTop) / (bar + DateRoomTokens.barGap)).toInt().coerceAtLeast(0)

    /** The year at its own size. */
    val year: Dp = year(DateRoomTokens.miniDayHeight) + DateRoomTokens.yearRowGap * (DateRoomTokens.YEAR_ROWS - 1)

    /** The least the year takes: its rows of months with every day still legible. */
    val leastYear: Dp = year(miniDay)

    private fun year(day: Dp): Dp =
        DateRoomTokens.yearTop +
            (
                miniTitle + DateRoomTokens.miniTitleGap +
                    day * DateRoomTokens.MONTH_ROWS + DateRoomTokens.miniBottom
            ) * DateRoomTokens.YEAR_ROWS
}

@Composable
internal fun rememberDateSizes(dotted: Boolean = true): DateSizes {
    val density = LocalDensity.current
    return remember(density, dotted) {
        with(density) {
            DateSizes(
                letter = DateRoomTokens.letterLineHeight.toDp(),
                number = TypeScale.bodyLineHeight.toDp(),
                miniTitle = DateRoomTokens.miniTitleLineHeight.toDp(),
                miniDay =
                    min(
                        max(DateRoomTokens.miniDayMinHeight, TypeScale.badge.toDp()),
                        DateRoomTokens.miniDayHeight,
                    ),
                name = DateRoomTokens.barLineHeight.toDp(),
                dotted = dotted,
            )
        }
    }
}
