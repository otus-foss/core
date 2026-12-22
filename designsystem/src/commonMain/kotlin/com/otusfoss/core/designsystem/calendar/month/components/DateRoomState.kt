package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.coerceAtMost
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.otusfoss.core.designsystem.calendar.month.elements.DateSizes
import com.otusfoss.core.designsystem.calendar.month.elements.monthWeeks
import com.otusfoss.core.designsystem.calendar.month.elements.rememberDateSizes
import com.otusfoss.core.designsystem.shared.panels.components.GROWN_EXPANDED_STOP
import com.otusfoss.core.designsystem.shared.panels.components.GROWN_LAST_STOP
import com.otusfoss.core.designsystem.shared.panels.components.PanelExpansion
import com.otusfoss.core.designsystem.shared.panels.components.PanelMotion
import com.otusfoss.core.designsystem.shared.panels.components.grownPanelHeight
import com.otusfoss.core.designsystem.shared.panels.components.grownStopHeight
import com.otusfoss.core.designsystem.shared.panels.components.rememberPanelExpansion
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.YearMonth

/** What a [DateRoom] shows: the week strip at the panel's usual height, its month, or its year. */
public enum class DateStop { Week, Month, Year }

/**
 * How far a control panel's [DateRoom] is open. A drag on the panel moves between the stops, and
 * [show] and [next] move there from code, such as from a tap on the [MonthPill]. Make one with
 * [rememberDateRoomState].
 */
@Stable
public class DateRoomState internal constructor(
    /** The panel's growth past the week strip, such as for a page that dims while it is open. */
    public val expansion: PanelExpansion,
    private val strip: Dp,
    internal val yearHeight: Dp,
    private val monthShort: Dp,
    private val yearShort: Dp,
) {
    /** Whether the window is too short for the month or the year, which then scroll. */
    internal val scrolls: Boolean = monthShort > 0.dp || yearShort > 0.dp

    /** How much more than the room it has the drawing needs at [position], between the stops. */
    internal fun short(position: Float): Dp =
        if (position <= 1f) monthShort * position else lerp(monthShort, yearShort, position - 1f)

    /** The stop the panel rests on or heads to. */
    public val stop: DateStop
        get() =
            when (expansion.stop) {
                GROWN_EXPANDED_STOP -> DateStop.Month
                GROWN_LAST_STOP -> DateStop.Year
                else -> DateStop.Week
            }

    public fun show(stop: DateStop): Unit = expansion.expandTo(stop.ordinal)

    /** Week, month, year, and back to the week. */
    public fun next(): Unit = show(DateStop.entries[(stop.ordinal + 1) % DateStop.entries.size])

    /** The control panel's motion with [content], a [DateRoom], in its resting room. */
    public fun motion(content: @Composable () -> Unit): PanelMotion =
        PanelMotion(expansion = expansion, expanded = content).resting(strip)
}

/**
 * The state of a [DateRoom] that shows [month] in weeks starting on [weekStart]. The month stop
 * fits the month's weeks, and the year stop fills the window down to [bottomClearance], the room
 * the action bar takes. In a window too short for either, such as a phone on its side, its days
 * keep their height and scroll, and a drag past the last one moves the panel. The room stands at
 * [startsAt] from its first frame, such as one a screen comes back to.
 */
@Composable
public fun rememberDateRoomState(
    month: YearMonth,
    weekStart: DayOfWeek,
    bottomClearance: Dp = ActionBarTokens.height + ActionBarTokens.barInset * 2,
    startsAt: DateStop = DateStop.Week,
): DateRoomState {
    val sizes = rememberDateSizes()
    val rows = remember(month, weekStart) { monthWeeks(month, weekStart).size }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val full = grownPanelHeight(above = top + PanelTokens.headerRowHeight, below = bottom + bottomClearance)
    // A month that does not fit stops under the year, so a drag still moves between the two.
    val natural = monthRoom(sizes, rows)
    val monthRoom = natural.coerceAtMost(full - DateRoomTokens.shortStopStep)
    val expansion =
        rememberPanelExpansion(
            listOf(monthRoom - sizes.strip, full - sizes.strip).map { it.coerceAtLeast(0.dp) },
            content = rows,
            skips = false,
            startsAt = startsAt.ordinal,
        )
    // The year's days keep clear of the handle under them.
    val year = full - grownStopHeight(0.dp)
    val monthShort = (natural - monthRoom).coerceAtLeast(0.dp)
    val yearShort = (sizes.year - year).coerceAtLeast(0.dp)
    return remember(expansion, sizes.strip, year, monthShort, yearShort) {
        DateRoomState(expansion, sizes.strip, year, monthShort, yearShort)
    }
}

/** The month's room: its weekday letters and [rows] weeks, with the grab handle below. */
private fun monthRoom(
    sizes: DateSizes,
    rows: Int,
): Dp = grownStopHeight(DateRoomTokens.monthTop + sizes.grid(rows))
