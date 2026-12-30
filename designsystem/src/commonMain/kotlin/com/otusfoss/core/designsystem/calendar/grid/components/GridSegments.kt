package com.otusfoss.core.designsystem.calendar.grid.components

import com.otusfoss.core.designsystem.shared.day.components.DayMinutes
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus

/** The minutes of a day in the grid. It has 24 hours also when the clocks change. */
internal const val DAY_MINUTES = 24 * 60

/**
 * A block's part of one day: the [minutes] it takes, and where it is [drawn], at least
 * [LEAST_MINUTES][TimeGridTokens.LEAST_MINUTES] long and inside the day.
 */
internal class Segment(
    val block: GridBlock,
    val minutes: DayMinutes,
) {
    val drawn: DayMinutes =
        minOf(minutes.start, DAY_MINUTES - TimeGridTokens.LEAST_MINUTES).let { start ->
            DayMinutes(start, maxOf(minutes.end, start + TimeGridTokens.LEAST_MINUTES))
        }
}

/** The parts of these blocks on [day], cut at its midnights. One without a length is on its start's day. */
internal fun List<GridBlock>.segmentsOn(day: LocalDate): List<Segment> {
    val from = day.atTime(MIDNIGHT)
    val until = day.plus(1, DateTimeUnit.DAY).atTime(MIDNIGHT)
    return filter { it.start < until && (it.end > from || it.start >= from) }
        .map { Segment(it, DayMinutes(it.start.minuteOn(day), it.end.minuteOn(day))) }
}

/** The minute of [day] this falls on, at its midnights when it is on another day. */
internal fun LocalDateTime.minuteOn(day: LocalDate): Int =
    when {
        date < day -> 0
        date > day -> DAY_MINUTES
        else -> hour * MINUTES_PER_HOUR + minute
    }

/** A whole-day block over the shown days from column [first] to [last], in [row] of the rows above the hours. */
internal class WholeDaySpan(
    val block: GridBlock,
    val first: Int,
    val last: Int,
    val row: Int,
)

/** The whole-day blocks of [days], cut at their edges, each in the first row that is free for it. */
internal fun List<GridBlock>.wholeDaySpans(days: List<LocalDate>): List<WholeDaySpan> {
    // The last column each row is taken up to.
    val rows = mutableListOf<Int>()
    return filter { it.wholeDay }
        .mapNotNull { block -> block.columnsIn(days)?.let { block to it } }
        .sortedWith(compareBy({ it.second.first }, { -it.second.last }, { it.first.title }))
        .map { (block, columns) ->
            val free = rows.indexOfFirst { it < columns.first }
            val row = if (free >= 0) free else rows.size
            if (free >= 0) rows[free] = columns.last else rows += columns.last
            WholeDaySpan(block, columns.first, columns.last, row)
        }
}

/** The columns of [days] that this whole-day block covers, or null outside them. */
private fun GridBlock.columnsIn(days: List<LocalDate>): IntRange? {
    val endsAtMidnight = end.time == MIDNIGHT && end.date > start.date
    val lastDay = if (endsAtMidnight) end.date.minus(1, DateTimeUnit.DAY) else end.date
    val first = days.indexOfFirst { it >= start.date }
    val last = days.indexOfLast { it <= lastDay }
    return (first..last).takeIf { first >= 0 && last >= first }
}

private val MIDNIGHT = LocalTime(0, 0)
