package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.otusfoss.core.designsystem.calendar.month.elements.DateSizes
import com.otusfoss.core.designsystem.calendar.month.elements.rememberDateSizes
import com.otusfoss.core.designsystem.shared.panels.components.grownPanelHeight
import com.otusfoss.core.designsystem.shared.panels.components.grownStopHeight
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens

/**
 * The heights of a panel's room at the stops of a [DateRoom] that shows a month of [rows] weeks, with
 * the grab handle below it, where the window leaves the room [most].
 */
@Immutable
internal data class DateHeights(
    private val sizes: DateSizes,
    private val rows: Int,
    private val most: Dp,
) {
    val strip: Dp = grownStopHeight(sizes.strip)
    private val year: Dp = grownStopHeight(sizes.year).coerceAtMost(most)
    private val wholeMonth: Dp = grownStopHeight(DateRoomTokens.monthTop + sizes.grid(rows))

    /** A month that does not fit stops under the year, so a drag still moves between the two. */
    val month: Dp = wholeMonth.coerceAtMost(year - DateRoomTokens.shortStopStep)

    /** What the year and the month's events have above the handle. */
    val yearContent: Dp = year - grownStopHeight(0.dp)
    val eventsContent: Dp = most - grownStopHeight(0.dp)

    private val monthShort = (wholeMonth - month).coerceAtLeast(0.dp)
    private val yearShort = (sizes.leastYear - yearContent).coerceAtLeast(0.dp)

    /** Whether the window is too short for the month or the year, which then scroll. */
    val scrolls: Boolean = monthShort > 0.dp || yearShort > 0.dp

    /** Whether every day of the longest month has room for an event's name when the month opens on them. */
    val fitNames: Boolean =
        monthShort == 0.dp &&
            sizes.barRows(sizes.pitchIn(eventsContent - DateRoomTokens.monthTop, DateRoomTokens.MONTH_ROWS)) > 0

    fun of(stop: DateStop): Dp =
        when (stop) {
            DateStop.Week -> strip
            DateStop.Month -> month
            DateStop.Year -> year
            DateStop.Events -> most
        }

    /** How much more room the drawing needs than it has at [position], from the week to the month and the year. */
    fun short(position: Float): Dp =
        if (position <= 1f) monthShort * position else lerp(monthShort, yearShort, position - 1f)
}

@Composable
internal fun rememberDateHeights(rows: Int): DateHeights {
    val sizes = rememberDateSizes()
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bar = ActionBarTokens.height + ActionBarTokens.barInset * 2
    val most = grownPanelHeight(above = top + PanelTokens.headerRowHeight, below = bottom + bar)
    return remember(sizes, rows, most) { DateHeights(sizes, rows, most) }
}
