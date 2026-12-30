package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.lerp
import com.otusfoss.core.designsystem.shared.panels.components.PanelExpansion

/**
 * How a [DateRoom] stands by the height of its panel's room: at rest on the week or the month, by the
 * [share] from 0 to 1 it is on its way between the two, and as far as the [expansion] takes it from
 * there. Past the month it shows what lies [beyond]: the year, or the month's events.
 */
internal class DateRest(
    private val density: Density,
    private val expansion: PanelExpansion,
    private val heights: () -> DateHeights,
    private val month: () -> Dp,
    private val share: () -> Float,
    private val beyond: () -> DateStop,
) {
    val height: Dp get() = restingHeight(heights().strip, month(), share())

    /**
     * 0 for the week, 1 for the month, and 2 for the year. It goes by the whole height, so a room that is
     * already open holds still while its resting height takes over from the [expansion].
     */
    val position: Float
        get() =
            when {
                share() == 0f && beyond() == DateStop.Year -> expansion.heldPosition
                isPastMonth -> if (beyond() == DateStop.Year) 1f + pastMonth else 1f
                else -> (room - heights().strip) / (month() - heights().strip)
            }

    /** How far the month is open on its events, from 0 to 1. */
    val named: Float get() = if (beyond() == DateStop.Events) pastMonth else 0f

    /** How far the room is from the month to what lies beyond it, from 0 to 1. */
    val pastMonth: Float
        get() {
            val month = month()
            val last = heights().of(beyond())
            return if (last <= month) 0f else ((room - month) / (last - month)).coerceIn(0f, 1f)
        }

    val isPastMonth: Boolean get() = room > month()

    private val room: Dp get() = height + with(density) { expansion.height.toDp() }
}

/** The room's height at [share] of the way from the week [strip] to the [month]. */
internal fun restingHeight(
    strip: Dp,
    month: Dp,
    share: Float,
): Dp = lerp(strip, month, share)
