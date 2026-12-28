package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.daysUntil
import kotlinx.datetime.number

/**
 * This rule for a series whose start moves from [from] to [to]: the parts that describe the old
 * date describe the new one. Null when the rule's days cannot move with it, such as the last weekday
 * of a month.
 */
internal fun RecurrenceRule.movedTo(
    from: LocalDate,
    to: LocalDate,
): RecurrenceRule? {
    val days = from.daysUntil(to)
    return when {
        days == 0 -> this
        byYearDay.isNotEmpty() || byWeekNo.isNotEmpty() || bySetPosition.isNotEmpty() -> null
        frequency == Frequency.Daily || frequency == Frequency.Weekly -> turnedBy(days)
        else -> redated(from, to)
    }
}

// The same pattern [days] later: its weekdays turn along, and so does the week that intervals count.
private fun RecurrenceRule.turnedBy(days: Int): RecurrenceRule? {
    if (byMonth.isNotEmpty() || byMonthDay.isNotEmpty()) return null
    return copy(
        byDay = byDay.map { it.copy(day = it.day.turnedBy(days)) },
        firstDayOfWeek = if (interval > 1 && byDay.isNotEmpty()) firstDayOfWeek.turnedBy(days) else firstDayOfWeek,
    )
}

private fun RecurrenceRule.redated(
    from: LocalDate,
    to: LocalDate,
): RecurrenceRule? {
    // Without a month, a yearly rule's numbered weekdays count within the year.
    val countsInYear = frequency == Frequency.Yearly && byMonth.isEmpty() && byDay.isNotEmpty()
    val months = movedMonths(from, to)
    val monthDays = movedMonthDays(from, to)
    val weekdays = movedWeekdays(from, to)
    return when {
        countsInYear || months == null -> null
        monthDays == null || weekdays == null -> null
        else -> copy(byMonth = months, byMonthDay = monthDays, byDay = weekdays)
    }
}

private fun RecurrenceRule.movedMonths(
    from: LocalDate,
    to: LocalDate,
): List<Int>? =
    when {
        byMonth.isEmpty() || from.month == to.month -> byMonth
        byMonth == listOf(from.month.number) -> listOf(to.month.number)
        else -> null
    }

private fun RecurrenceRule.movedMonthDays(
    from: LocalDate,
    to: LocalDate,
): List<Int>? =
    when (byMonthDay) {
        emptyList<Int>() -> byMonthDay
        listOf(from.day) -> listOf(to.day)
        listOf(from.dayFromEnd()) -> listOf(if (from.entersMonth(to)) to.day else to.dayFromEnd())
        else -> null
    }

private fun RecurrenceRule.movedWeekdays(
    from: LocalDate,
    to: LocalDate,
): List<NDay>? {
    if (byDay.isEmpty()) return byDay
    return byDay
        .singleOrNull()
        ?.takeIf { it.day == from.dayOfWeek }
        ?.onDate(from, to)
        ?.let(::listOf)
}

// The weekday of the new date, numbered the same way as before: from the start or the end of its month.
private fun NDay.onDate(
    from: LocalDate,
    to: LocalDate,
): NDay? {
    val nth = nthOfPeriod
    val fromEnd = (to.monthLength() - to.day) / DAYS_IN_WEEK + 1
    val fromStart = (to.day - 1) / DAYS_IN_WEEK + 1
    return when {
        nth == null -> NDay(to.dayOfWeek)

        !isNth(nth, from.day, from.monthLength()) -> null

        // Many months lack a fifth one, so the fifth becomes the last.
        fromStart > LAST_SURE_WEEK -> NDay(to.dayOfWeek, -fromEnd)

        nth < 0 && fromEnd <= LAST_SURE_WEEK && !from.entersMonth(to) -> NDay(to.dayOfWeek, -fromEnd)

        else -> NDay(to.dayOfWeek, fromStart)
    }
}

// A date that moved into the first week of another month is meant as an early one there.
private fun LocalDate.entersMonth(to: LocalDate): Boolean = to.month != month && to.day <= DAYS_IN_WEEK

private fun LocalDate.monthLength(): Int = YearMonth(year, month).numberOfDays

// As `byMonthDay` counts it from the end, so -1 is the last day.
private fun LocalDate.dayFromEnd(): Int = day - monthLength() - 1

private const val LAST_SURE_WEEK = 4
