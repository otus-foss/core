package com.otusfoss.core.designsystem.shared.dates.components

import com.otusfoss.core.designsystem.shared.dates.elements.startOfWeek
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/** One Monday-based timeline; only the outer limits can contain empty cells. */
internal class CalendarWeeks(
    val last: LocalDate,
) {
    val first = LocalDate(CalendarTokens.MIN_YEAR, Month.JANUARY, 1)
    private val firstMonday = first.startOfWeek()
    val count = firstMonday.daysUntil(last) / CalendarTokens.DAYS_PER_WEEK + 1

    fun indexOf(date: LocalDate): Int =
        (firstMonday.daysUntil(date.coerceIn(first, last)) / CalendarTokens.DAYS_PER_WEEK).coerceIn(0, count - 1)

    fun startOfWeek(index: Int): LocalDate =
        firstMonday.plus(index.coerceIn(0, count - 1) * CalendarTokens.DAYS_PER_WEEK, DateTimeUnit.DAY)

    // A mixed week adopts the month it enters, matching jumps to the week containing the first.
    fun visibleMonth(index: Int): LocalDate =
        startOfWeek(index)
            .plus(CalendarTokens.DAYS_PER_WEEK - 1, DateTimeUnit.DAY)
            .coerceIn(first, last)
            .yearMonth
            .firstDay
}
