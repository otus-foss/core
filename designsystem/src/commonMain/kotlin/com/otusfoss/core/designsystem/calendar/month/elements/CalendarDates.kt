package com.otusfoss.core.designsystem.calendar.month.elements

import androidx.compose.runtime.Immutable
import androidx.compose.ui.util.lerp
import com.otusfoss.core.dateformat.DateFormatter
import com.otusfoss.core.dateformat.formatLongDay
import com.otusfoss.core.designsystem.shared.dates.elements.startOfWeek
import com.otusfoss.core.designsystem.shared.day.elements.spokenAnswer
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.daysUntil
import kotlinx.datetime.plus
import kotlinx.datetime.yearMonth

/**
 * What a week, month, or year of days shows: [today], the [selected] days, such as one day or
 * three in a row, the day the week starts on, and the [events] on them, in the order of a day: whole
 * days first, then by their start. The [formatter] names the days for screen readers. With
 * [showsSelection] off, no day is filled, such as on a month page that lists the coming days instead
 * of one. Only the days in [allowed] can be picked, or every day without it, and no page turns past
 * its months.
 */
@Immutable
public data class CalendarDates(
    public val today: LocalDate,
    public val selected: ClosedRange<LocalDate>,
    public val weekStart: DayOfWeek,
    public val formatter: DateFormatter,
    public val events: List<DateEvent> = emptyList(),
    public val showsSelection: Boolean = true,
    public val allowed: ClosedRange<LocalDate>? = null,
)

internal fun CalendarDates.allows(day: LocalDate): Boolean = allowed == null || day in allowed

internal fun CalendarDates.allows(month: YearMonth): Boolean =
    allowed == null || (month.lastDay >= allowed.start && month.firstDay <= allowed.endInclusive)

internal const val MONTHS_IN_YEAR = 12

/** The months from the start of year 0 to this one, which puts months in order. */
internal val YearMonth.monthNumber: Int
    get() = year * MONTHS_IN_YEAR + month.ordinal

/** The weeks that hold [month], each seven days from the week's start, from four to six of them. */
internal fun monthWeeks(
    month: YearMonth,
    weekStart: DayOfWeek,
): List<List<LocalDate>> {
    val first = month.firstDay.startOfWeek(weekStart)
    val rows = first.daysUntil(month.lastDay) / CalendarTokens.DAYS_PER_WEEK + 1
    return List(rows) { row ->
        List(CalendarTokens.DAYS_PER_WEEK) { first.plus(row * CalendarTokens.DAYS_PER_WEEK + it, DateTimeUnit.DAY) }
    }
}

/** Every day in [month]'s weeks, with the ones from the months around it. */
internal fun monthDays(
    month: YearMonth,
    weekStart: DayOfWeek,
): ClosedRange<LocalDate> {
    val weeks = monthWeeks(month, weekStart)
    return weeks.first().first()..weeks.last().last()
}

/**
 * The [selected] columns of a week, drawn in as far as the year [shrunk] the [month] onto its own
 * days, so the fill does not reach a day without a number. The week holds some of the month.
 */
internal fun numberedColumns(
    selected: ClosedFloatingPointRange<Float>,
    days: List<LocalDate>,
    month: YearMonth,
    shrunk: Float,
): ClosedFloatingPointRange<Float> {
    val first = days.indexOfFirst { it.yearMonth == month }.toFloat()
    val last = days.indexOfLast { it.yearMonth == month }.toFloat()
    val start = lerp(selected.start, maxOf(selected.start, first), shrunk)
    return start..lerp(selected.endInclusive, minOf(selected.endInclusive, last), shrunk)
}

/** How a screen reader names [day] with its [events], such as "Friday, 25 December, today, PTO, Christmas lunch". */
internal fun CalendarDates.spoken(
    day: LocalDate,
    events: List<DateEvent>,
): String =
    listOfNotNull(formatter.formatLongDay(day), "today".takeIf { day == today })
        .plus(events.map { it.title.spokenAnswer(it.proposed, it.declined) })
        .joinToString()

/** The selection moved to start on [day], as long as it was. */
internal fun CalendarDates.selectionFrom(day: LocalDate): ClosedRange<LocalDate> =
    day..day.plus(selected.start.daysUntil(selected.endInclusive), DateTimeUnit.DAY)
