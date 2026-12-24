package com.otusfoss.core.designsystem.calendar.month.components

import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.calendar.month.elements.DatePage
import com.otusfoss.core.designsystem.calendar.month.elements.MONTHS_IN_YEAR
import com.otusfoss.core.designsystem.calendar.month.elements.allows
import com.otusfoss.core.designsystem.calendar.month.elements.monthNumber
import com.otusfoss.core.designsystem.calendar.month.elements.pageOf
import com.otusfoss.core.designsystem.shared.dates.elements.startOfWeek
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/**
 * How pages follow each other: [order] sorts them, so a greater one comes in from the end, and
 * [step] gives the page one before (-1) or after (1), or null at the last one. The [unit], such as
 * "week", names the turns for screen readers.
 */
internal class DateTurns<T>(
    val unit: String,
    val order: (T) -> Int,
    val step: (T, Int) -> T?,
)

/**
 * The turns of a page at [level]: by a week, which moves the selection along, or by a month or a
 * year, which leaves it.
 */
internal fun dateTurns(
    level: DateStop,
    dates: CalendarDates,
): DateTurns<DatePage> =
    when (level) {
        DateStop.Week -> {
            DateTurns("week", { it.weekNumber(dates) }, { page, by -> page.weeksOn(by, dates) })
        }

        DateStop.Month, DateStop.Events -> {
            DateTurns("month", {
                it.month.monthNumber
            }, { page, by -> page.monthsOn(by, dates).takeIf { dates.allows(it.month) } })
        }

        DateStop.Year -> {
            DateTurns("year", { it.month.year }, { page, by -> page.monthsOn(by * MONTHS_IN_YEAR, dates) })
        }
    }

private fun DatePage.weekNumber(dates: CalendarDates): Int =
    focus
        .startOfWeek(dates.weekStart)
        .toEpochDays()
        .floorDiv(CalendarTokens.DAYS_PER_WEEK)
        .toInt()

private fun DatePage.weeksOn(
    weeks: Int,
    dates: CalendarDates,
): DatePage {
    val days = weeks * CalendarTokens.DAYS_PER_WEEK
    val moved = selected.start.plus(days, DateTimeUnit.DAY)..selected.endInclusive.plus(days, DateTimeUnit.DAY)
    return pageOf(moved.start.yearMonth, moved, dates.weekStart)
}

private fun DatePage.monthsOn(
    months: Int,
    dates: CalendarDates,
): DatePage = pageOf(month.plus(months, DateTimeUnit.MONTH), selected, dates.weekStart)
