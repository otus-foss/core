package com.otusfoss.core.designsystem.calendar.grid.components

import com.otusfoss.core.dateformat.paddedClockTime
import com.otusfoss.core.designsystem.shared.day.components.DayMinutes
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import kotlinx.datetime.LocalTime

/**
 * The stretches of a day that none of [segments] covers, long enough to hold an event. Screen
 * readers hear them between the events, and book one where a finger would hold.
 */
internal fun freeTimes(segments: List<Segment>): List<DayMinutes> {
    val free = mutableListOf<DayMinutes>()
    var covered = 0
    segments.map { it.minutes }.sortedBy { it.start }.forEach { taken ->
        if (taken.start > covered) free += DayMinutes(covered, taken.start)
        covered = maxOf(covered, taken.end)
    }
    if (covered < DAY_MINUTES) free += DayMinutes(covered, DAY_MINUTES)
    return free.filter { it.end - it.start >= TimeGridTokens.HOLD_MINUTES }
}

/**
 * When an event booked in [free] starts: at 09:00, or as near to it as an hour within [free]
 * allows, on a quarter hour.
 */
internal fun startIn(free: DayMinutes): Int {
    val start = maxOf(free.start, minOf(TimeGridTokens.MORNING_MINUTES, free.end - MINUTES_PER_HOUR))
    val step = TimeGridTokens.HOLD_MINUTES
    return (start + step - 1) / step * step
}

/** What a screen reader says of [free], such as "Free, 12:00 to 13:00". */
internal fun freeLabel(free: DayMinutes): String =
    when {
        free.start == 0 && free.end == DAY_MINUTES -> "Free all day"
        free.start == 0 -> "Free until ${clock(free.end)}"
        free.end == DAY_MINUTES -> "Free from ${clock(free.start)}"
        else -> "Free, ${clock(free.start)} to ${clock(free.end)}"
    }

/** [minutes] after midnight on the clock, such as "08:30". */
internal fun clock(minutes: Int): String =
    paddedClockTime(LocalTime(minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR))
