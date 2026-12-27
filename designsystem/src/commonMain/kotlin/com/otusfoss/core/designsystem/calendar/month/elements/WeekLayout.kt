package com.otusfoss.core.designsystem.calendar.month.elements

import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/**
 * Places [events], given in the order of a day, under the seven [days] of a week.
 *
 * Joined events come first, the longest on top, each in one row over all its days, or in parts
 * where the open month has no such row left. The others take the rows that are free on their day.
 * At rest at most [DateRoomTokens.MAX_LINES] lines stand above each other. A joined event past those
 * has a dot on each of its days instead, and all of them grow into its bar. The open month has room
 * for [rows] bars a day, and leaves out what does not fit.
 */
internal fun weekPlaces(
    days: List<LocalDate>,
    events: List<DateEvent>,
    rows: Int,
): WeekPlaces {
    val here = events.filter { it.days.start <= days.last() && it.days.endInclusive >= days.first() }
    val restRows = FreeRows()
    val barRows = FreeRows()
    // A month that does not open on its events has no rows to run out of.
    val open = if (rows > 0) rows else Int.MAX_VALUE
    val joined =
        here.filter { it.joined }.sortedWith(longestFirst).flatMap { event ->
            val columns = event.columnsIn(days)
            // A declined event does not show at rest, so it takes no line there. It only comes from one.
            val most = DateRoomTokens.MAX_LINES
            val line = if (event.declined) null else restRows.take(columns, most)
            val parts = barRows.take(columns, open)?.let { listOf(columns to it) } ?: barRows.takeByDay(columns)
            parts.map { (over, row) ->
                val rest = if (event.declined) minOf(row, most) else line
                Bar(event, over, row, rest?.let(RestPlace::Line))
            }
        }
    val single =
        days.indices.map { column ->
            here
                .filter { !it.joined && days[column] in it.days }
                .map { Bar(it, column..column, barRows.take(column..column), line = null) }
        }
    val byDay = days.indices.map { column -> joined.filter { column in it.columns } + single[column] }
    val dots =
        byDay.mapIndexed { column, bars ->
            val shown = bars.filter { it.line == null && !it.event.declined }
            DayDots(column, shown.map { it.event.calendar }.distinct(), restRows.take(column..column))
        }
    return WeekPlaces(
        (joined + single.flatten())
            .flatMap {
                it.placesIn(
                    days,
                    dots,
                    fits = it.row < rows,
                )
            }.leading()
            .sortedWith(backToFront),
        byDay.map { day -> day.sortedBy { it.row }.map { it.event } },
    )
}

private val longestFirst =
    compareBy<DateEvent>({ it.days.endInclusive.daysUntil(it.days.start) }, { it.days.start })

/** What shows at rest is in front, and so is a bar above another, which passes over it on its way down. */
private val backToFront = compareBy<EventPlace>({ it.leads }, { -it.row })

/** The columns of [week] this event covers, which it has to touch. */
private fun DateEvent.columnsIn(week: List<LocalDate>): IntRange =
    week.indexOfFirst { it >= days.start }..week.indexOfLast { it <= days.endInclusive }

/** The [row] of an event's bar over [columns] in the open month, and its [line] at rest, if it has one. */
private class Bar(
    val event: DateEvent,
    val columns: IntRange,
    val row: Int,
    val line: RestPlace.Line?,
) {
    /**
     * This bar out of its line in [week], or out of a dot on each of its days, of which the first one's
     * bar stays. None does unless it [fits] the open month.
     */
    fun placesIn(
        week: List<LocalDate>,
        dots: List<DayDots>,
        fits: Boolean,
    ): List<EventPlace> {
        val origins = if (line != null) listOf(line) else columns.map { dots[it].dotOf(event) }
        return origins.mapIndexed { index, rest ->
            EventPlace(
                event,
                columns,
                rest,
                row,
                stays = fits && index == 0,
                startsBefore = event.joined && event.days.start < week[columns.first],
                endsAfter = event.joined && event.days.endInclusive > week[columns.last],
            )
        }
    }
}

/**
 * One event shows per dot, the first of its calendar. One without a dot of its own waits behind the
 * last. A declined one never shows.
 */
private fun List<EventPlace>.leading(): List<EventPlace> {
    val shown =
        filter { it.rest is RestPlace.Dot && !it.event.declined }
            .groupBy { it.rest }
            .map { (_, behind) -> behind.first() }
            .toSet()
    return map { it.copy(leads = !it.event.declined && (it.rest is RestPlace.Line || it in shown)) }
}

/** The [calendars] with events in [column] that have no line, whose dots stand in [row]. */
private class DayDots(
    private val column: Int,
    private val calendars: List<String>,
    private val row: Int,
) {
    /** The dot of [event]. A declined one alone in its calendar comes from the first. */
    fun dotOf(event: DateEvent): RestPlace.Dot = dotAt(calendars.indexOf(event.calendar).coerceAtLeast(0))

    private fun dotAt(index: Int): RestPlace.Dot {
        val count = calendars.size.coerceIn(1, DateRoomTokens.MAX_DOTS)
        return RestPlace.Dot(row, column, index.coerceAtMost(count - 1), count)
    }
}

/** The rows under a week's numbers, each taken over some of its columns. */
private class FreeRows {
    private val taken = mutableListOf<BooleanArray>()

    /** By column, a row above which all are taken, so a day of many events is not searched from the top. */
    private val searched = IntArray(CalendarTokens.DAYS_PER_WEEK)

    /** Takes each column's own first free row, keeping neighbors that get the same one together. */
    fun takeByDay(columns: IntRange): List<Pair<IntRange, Int>> =
        columns.fold(emptyList()) { parts, column ->
            val row = take(column..column)
            val last = parts.lastOrNull()
            if (last?.second != row) return@fold parts + (column..column to row)
            parts.dropLast(1) + (last.first.first..column to row)
        }

    /** Takes the first row that is free over all of [columns]. */
    fun take(columns: IntRange): Int = checkNotNull(take(columns, Int.MAX_VALUE))

    /** The same among the first [most] rows, or null when none of those is free. */
    fun take(
        columns: IntRange,
        most: Int,
    ): Int? {
        val free = (columns.maxOf { searched[it] }..<taken.size).firstOrNull { row -> columns.none { taken[row][it] } }
        val row = free ?: taken.size
        if (row >= most) return null
        if (row == taken.size) taken += BooleanArray(CalendarTokens.DAYS_PER_WEEK)
        columns.forEach { taken[row][it] = true }
        if (columns.first == columns.last) searched[columns.first] = row + 1
        return row
    }
}
