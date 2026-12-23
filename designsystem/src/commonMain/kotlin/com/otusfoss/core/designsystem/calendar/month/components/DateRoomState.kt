package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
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
import com.otusfoss.core.designsystem.theme.motion.motionTween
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
    /** The panel's growth past its resting height, such as for a page that dims while it is open. */
    public val expansion: PanelExpansion,
    private val rest: DateRest,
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
                else -> rest.stop
            }

    /** How far the room is open: 0 for the week, 1 for the month, and 2 for the year. */
    internal val position: Float get() = rest.position(expansion)

    public fun show(stop: DateStop): Unit = expansion.expandTo(stop.ordinal)

    /** Week, month, year, and back to the week. */
    public fun next(): Unit = show(DateStop.entries[(stop.ordinal + 1) % DateStop.entries.size])

    /** The control panel's motion with [content], a [DateRoom], in its resting room. */
    public fun motion(content: @Composable () -> Unit): PanelMotion =
        PanelMotion(expansion = expansion, expanded = content).resting(rest.height)
}

/**
 * How a [DateRoom] stands while its panel is not grown: at its [stop], the week or the month, and
 * at [share] from 0 to 1 on its way between the two. The heights are those of the panel's room.
 */
internal class DateRest(
    val stop: DateStop,
    private val density: Density,
    private val strip: Dp,
    private val month: () -> Dp,
    private val year: Dp,
    private val share: () -> Float,
) {
    val height: Dp get() = lerp(strip, month(), share())

    /**
     * The room's position by its whole height, so a room that is already open holds still while its
     * resting height takes over from the [expansion].
     */
    fun position(expansion: PanelExpansion): Float {
        if (share() == 0f) return expansion.heldPosition
        val month = month()
        val room = height + with(density) { expansion.height.toDp() }
        return if (room <= month) (room - strip) / (month - strip) else 1f + (room - month) / (year - month)
    }
}

/**
 * The state of a [DateRoom] that shows [month] in weeks starting on [weekStart]. The month stop
 * fits the month's weeks, and the year stop its months, down to the action bar at most. In a window too
 * short for either, such as a phone on its side, its days keep their height and scroll, and a drag
 * past the last one moves the panel. The room stands at [startsAt] from its first frame, such as one
 * a screen comes back to.
 *
 * With [restsAt] the month, the room rests there and the week strip unfolds into it, for a page
 * that always shows its month. Collapse the [expansion][DateRoomState.expansion] on the way there and
 * keep it out of the panel's motion, since that room does not grow.
 */
@Composable
public fun rememberDateRoomState(
    month: YearMonth,
    weekStart: DayOfWeek,
    startsAt: DateStop = DateStop.Week,
    restsAt: DateStop = DateStop.Week,
): DateRoomState {
    val sizes = rememberDateSizes()
    val rows = remember(month, weekStart) { monthWeeks(month, weekStart).size }
    val top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val bar = ActionBarTokens.height + ActionBarTokens.barInset * 2
    val most = grownPanelHeight(above = top + PanelTokens.headerRowHeight, below = bottom + bar)
    val full = grownStopHeight(sizes.year).coerceAtMost(most)
    // A month that does not fit stops under the year, so a drag still moves between the two.
    val natural = monthRoom(sizes, rows)
    val monthRoom = natural.coerceAtMost(full - DateRoomTokens.shortStopStep)
    val strip = grownStopHeight(sizes.strip)
    val resting = restsAt == DateStop.Month
    val expansion =
        rememberPanelExpansion(
            listOf(monthRoom - strip, full - strip).map { it.coerceAtLeast(0.dp) },
            content = rows,
            skips = false,
            startsAt = if (resting) 0 else startsAt.ordinal,
        )
    // The year's days keep clear of the handle under them.
    val year = full - grownStopHeight(0.dp)
    val monthShort = (natural - monthRoom).coerceAtLeast(0.dp)
    val yearShort = (sizes.leastYear - year).coerceAtLeast(0.dp)
    val density = LocalDensity.current
    val restingMonth = animateDpAsState(monthRoom, motionTween(), "Resting month")
    val share = animateFloatAsState(if (resting) 1f else 0f, motionTween(), label = "Resting stop")
    return remember(expansion, density, restsAt, strip, year, monthShort, yearShort) {
        val rest = DateRest(restsAt, density, strip, restingMonth::value, full, share::value)
        DateRoomState(expansion, rest, year, monthShort, yearShort)
    }
}

/** The month's room: its weekday letters and [rows] weeks, with the grab handle below. */
private fun monthRoom(
    sizes: DateSizes,
    rows: Int,
): Dp = grownStopHeight(DateRoomTokens.monthTop + sizes.grid(rows))
