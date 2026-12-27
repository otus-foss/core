package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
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

/** A month of the year view as days since the epoch: its [first], how many, and the first's [column]. */
internal class MiniMonth(
    month: YearMonth,
    weekStart: DayOfWeek,
) {
    val first: Long = month.firstDay.toEpochDays()
    val days: Int = month.numberOfDays
    val column: Int = (month.firstDay.dayOfWeek.ordinal - weekStart.ordinal).mod(CalendarTokens.DAYS_PER_WEEK)
}

/**
 * Everything a page draws from: its days, their events, the sizes, and the measured text. The grid
 * grows to [namedHeight] in the open month, if it opens.
 */
internal class DateScene(
    val page: DatePage,
    val dates: CalendarDates,
    val sizes: DateSizes,
    val names: DateNames,
    namedHeight: Dp? = null,
) {
    val glyphs: DateGlyphs = names.glyphs
    val months: List<MiniMonth> = Month.entries.map { MiniMonth(YearMonth(page.month.year, it), dates.weekStart) }

    val weeks: List<List<LocalDate>> = monthWeeks(page.month, dates.weekStart)

    /** Today's number, in a shade that reads on the selected days' fill while it is one of them. */
    val todayColor: Color
        get() {
            val filled = dates.showsSelection && dates.today in page.selected
            return if (filled) OtusColors.accentOnSelected else OtusColors.accentLight
        }

    /** From one week to the next in the open month. */
    val namedPitch: Dp = if (namedHeight == null) sizes.pitch else sizes.pitchIn(namedHeight, weeks.size)

    /** How many bars a day has room for in the open month. */
    val barRows: Int = if (namedHeight == null) 0 else sizes.barRows(namedPitch)
    val places: List<WeekPlaces> = weeks.map { weekPlaces(it, dates.events, barRows) }
    val focusRow: Int = weeks.indexOfFirst { page.focus in it }.coerceAtLeast(0)
    val monthIndex: Int = page.month.month.ordinal
}
