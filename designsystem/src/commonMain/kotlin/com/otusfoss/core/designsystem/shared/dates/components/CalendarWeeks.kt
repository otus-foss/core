package com.otusfoss.core.designsystem.shared.dates.components

import com.otusfoss.core.designsystem.shared.dates.elements.startOfWeek
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/**
 * One timeline of weeks that start on [weekStart] around [today]; only the outer limits can contain
 * empty cells. Of the days it shows, only the [selectable] ones can be picked. [latest] ends it on
 * another day than [days] would. [dayName] is what a screen reader calls a day.
 */
internal class CalendarWeeks(
    val today: LocalDate,
    days: RangeDays = RangeDays.UntilToday,
    latest: LocalDate? = null,
    val weekStart: DayOfWeek = DayOfWeek.MONDAY,
    val dayName: (LocalDate) -> String = LocalDate::toString,
) {
    val first =
        when (days) {
            RangeDays.UntilToday -> LocalDate(CalendarTokens.MIN_YEAR, Month.JANUARY, 1)
            RangeDays.FromToday -> today.yearMonth.firstDay
        }
    val last =
        latest ?: when (days) {
            RangeDays.UntilToday -> today
            RangeDays.FromToday -> today.plus(1, DateTimeUnit.YEAR)
        }
    val selectable: ClosedRange<LocalDate> = (if (days == RangeDays.FromToday) today else first)..last
    private val firstRow = first.startOfWeek(weekStart)
    val count = firstRow.daysUntil(last) / CalendarTokens.DAYS_PER_WEEK + 1

    fun indexOf(date: LocalDate): Int =
        (firstRow.daysUntil(date.coerceIn(first, last)) / CalendarTokens.DAYS_PER_WEEK).coerceIn(0, count - 1)

    fun startOfWeek(index: Int): LocalDate =
        firstRow.plus(index.coerceIn(0, count - 1) * CalendarTokens.DAYS_PER_WEEK, DateTimeUnit.DAY)

    // A mixed week adopts the month it enters, matching jumps to the week containing the first.
    fun visibleMonth(index: Int): LocalDate =
        startOfWeek(index)
            .plus(CalendarTokens.DAYS_PER_WEEK - 1, DateTimeUnit.DAY)
            .coerceIn(first, last)
            .yearMonth
            .firstDay
}
