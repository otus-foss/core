package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.calendar.month.elements.monthWeeks
import com.otusfoss.core.designsystem.shared.panels.components.PanelExpansion
import com.otusfoss.core.designsystem.shared.panels.components.PanelMotion
import com.otusfoss.core.designsystem.shared.panels.components.rememberPanelExpansion
import com.otusfoss.core.designsystem.theme.motion.motionTween
import kotlinx.coroutines.flow.takeWhile
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.YearMonth

/**
 * What a [DateRoom] shows: the week strip at the panel's usual height, its month, its year, or its
 * month as tall as the page, with the names of its [Events].
 */
public enum class DateStop { Week, Month, Year, Events }

/**
 * How far a control panel's [DateRoom] is open. A drag on the panel moves between the stops, and
 * [show] and [next] move there from code, such as from a tap on the [MonthPill]. Make one with
 * [rememberDateRoomState].
 */
@Stable
public class DateRoomState internal constructor(
    /** The panel's growth past its resting height, such as for a page that dims while it is open. */
    public val expansion: PanelExpansion,
    private val stops: List<DateStop>,
    private val rest: DateRest,
    internal val heights: DateHeights,
) {
    /** Whether the room opens any further than it rests. */
    public val opens: Boolean = stops.size > 1

    /** Whether a drag reaches [stop]. */
    internal fun has(stop: DateStop): Boolean = stop in stops

    /** The stop the panel rests on or heads to. */
    public val stop: DateStop get() = stops.getOrElse(expansion.stop) { stops.first() }

    /** How far the room is open: 0 for the week, 1 for the month, and 2 for the year. */
    internal val position: Float get() = rest.position

    /** How far the month is open on its events, from 0 to 1. */
    internal val named: Float get() = rest.named

    /**
     * How far the room is past its month, from 0 to 1 at the year or the month's events. Those stand
     * alone, so the page under the panel fades out by this much.
     */
    public val alone: Float get() = rest.pastMonth

    /** Goes to [stop], or to where the room rests when it does not have that one. */
    public fun show(stop: DateStop): Unit = expansion.expandTo(stops.indexOf(stop).coerceAtLeast(0))

    /** The stop after this one, and after the last one where the room rests. */
    internal val following: DateStop get() = stops[(stops.indexOf(stop) + 1) % stops.size]

    public fun next(): Unit = show(following)

    /** The control panel's motion with [content], a [DateRoom], in its resting room. */
    public fun motion(content: @Composable () -> Unit): PanelMotion =
        PanelMotion(expansion = expansion.takeIf { opens || it.expanded }, expanded = content).resting(rest.height)
}

/**
 * The state of a [DateRoom] that shows [month] in weeks starting on [weekStart]. The month stop
 * fits the month's weeks, and the year stop its months, down to the action bar at most. In a window too
 * short for either, such as a phone on its side, its days keep their height and scroll, and a drag
 * past the last one moves the panel. The room stands at [startsAt] from its first frame, such as one
 * a screen comes back to.
 *
 * With [restsAt] the month, the room rests there and the week strip unfolds into it, for a page
 * that always shows its month. From there it opens on the month's events, down to the action bar, as
 * long as the window has room for their names. A room that is open closes when its rest changes.
 */
@Composable
public fun rememberDateRoomState(
    month: YearMonth,
    weekStart: DayOfWeek,
    startsAt: DateStop = DateStop.Week,
    restsAt: DateStop = DateStop.Week,
): DateRoomState {
    val rows = remember(month, weekStart) { monthWeeks(month, weekStart).size }
    val heights = rememberDateHeights(rows)
    val resting = restsAt == DateStop.Month
    val restingMonth = animateDpAsState(heights.month, motionTween(), "Resting month")
    val share = animateFloatAsState(if (resting) 1f else 0f, motionTween(), label = "Resting stop")
    val last = if (resting) DateStop.Events else DateStop.Year
    // What the room is open on, which stays until it has closed.
    val beyond = remember { mutableStateOf(last) }
    val stops =
        remember(resting, heights.fitNames) {
            when {
                !resting -> listOf(DateStop.Week, DateStop.Month, DateStop.Year)
                heights.fitNames -> listOf(DateStop.Month, DateStop.Events)
                else -> listOf(DateStop.Month)
            }
        }
    val expansion =
        rememberPanelExpansion(
            if (resting) {
                // Follows the resting month at once, so the open panel's edge holds still while that changes.
                listOf(heights.of(last) - restingHeight(heights.strip, restingMonth.value, share.value))
            } else {
                // No lower than the room still is, which would cut it.
                listOf(heights.month, maxOf(heights.of(last), heights.of(beyond.value))).map { it - heights.strip }
            }.map { it.coerceAtLeast(0.dp) },
            content = rows.takeIf { !resting },
            skips = false,
            startsAt = stops.indexOf(startsAt).coerceAtLeast(0),
        )
    val density = LocalDensity.current
    val latest = rememberUpdatedState(heights)
    val rest =
        remember(expansion, density) {
            DateRest(density, expansion, latest::value, restingMonth::value, share::value, beyond::value)
        }
    LaunchedEffect(last) {
        if (beyond.value == last) return@LaunchedEffect
        expansion.collapse()
        snapshotFlow { rest.isPastMonth to expansion.moving }
            .takeWhile { (open) -> open }
            // A drag may have caught it on the way.
            .collect { (_, moving) -> if (!moving) expansion.collapse() }
        beyond.value = last
    }
    return remember(expansion, stops, rest, heights) { DateRoomState(expansion, stops, rest, heights) }
}
