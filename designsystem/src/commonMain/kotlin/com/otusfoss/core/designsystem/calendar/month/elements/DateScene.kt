package com.otusfoss.core.designsystem.calendar.month.elements

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

/**
 * One page of the week, month, or year: the shown [month], the [focus] day whose week the strip
 * shows, and the days [selected] on it. Paging swaps one for the next.
 */
internal data class DatePage(
    val month: YearMonth,
    val focus: LocalDate,
    val selected: ClosedRange<LocalDate>,
)

/**
 * The page that shows [month] with the selection, its week strip on the selected week when the
 * month's weeks hold it, which may be in the month before or after.
 */
internal fun pageOf(
    month: YearMonth,
    selected: ClosedRange<LocalDate>,
    weekStart: DayOfWeek,
): DatePage {
    val focus = selected.start.takeIf { it in monthDays(month, weekStart) } ?: month.firstDay
    return DatePage(month, focus, selected)
}

/** Everything a page draws from: its days, their sizes, and their measured text. */
internal class DateScene(
    val page: DatePage,
    val dates: CalendarDates,
    val sizes: DateSizes,
    val glyphs: DateGlyphs,
) {
    val weeks: List<List<LocalDate>> = monthWeeks(page.month, dates.weekStart)
    val focusRow: Int = weeks.indexOfFirst { page.focus in it }.coerceAtLeast(0)
    val monthIndex: Int = page.month.month.ordinal
}
