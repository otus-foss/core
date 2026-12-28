package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.YearMonth
import kotlinx.datetime.format
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus

internal const val DAYS_IN_WEEK = 7
internal const val MONTHS_IN_YEAR = 12
internal const val SHORTEST_MONTH = 28
private const val LAST_YEAR = 9999

/**
 * JSCalendar's LocalDateTime, which always has seconds, unlike [LocalDateTime.toString]. It is put
 * together by hand, since a formatter is slow where every occurrence of a month view needs it.
 */
internal fun LocalDateTime.toJsonText(): String =
    if (nanosecond == 0) {
        listOf(hour, minute, second).joinToString(":", "${date}T") { "$it".padStart(2, '0') }
    } else {
        format(LocalDateTime.Formats.ISO)
    }

internal fun String.toLocalDateTimeOrNull(): LocalDateTime? =
    // Far outside these years, another zone or one more day is past what a date can hold, which throws.
    LocalDateTime.Formats.ISO
        .parseOrNull(this)
        ?.takeIf { it.year in 1..LAST_YEAR }

internal fun LocalDate.isLeapDay(): Boolean = month.number == 2 && day > SHORTEST_MONTH

internal fun LocalDate.plusDays(days: Int): LocalDate = plus(days, DateTimeUnit.DAY)

/** The first day of this date's week, for weeks that start on [first]. */
internal fun LocalDate.weekStart(first: DayOfWeek): LocalDate =
    minus((dayOfWeek.isoDayNumber - first.isoDayNumber).mod(DAYS_IN_WEEK), DateTimeUnit.DAY)

internal fun DayOfWeek.turnedBy(days: Int): DayOfWeek = DayOfWeek.entries[(ordinal + days).mod(DAYS_IN_WEEK)]

/** Months since January of year 0, so months subtract and divide like numbers. */
internal fun LocalDate.monthIndex(): Int = year * MONTHS_IN_YEAR + month.number - 1

internal fun monthAt(index: Int): YearMonth = YearMonth(index.floorDiv(MONTHS_IN_YEAR), index.mod(MONTHS_IN_YEAR) + 1)

/**
 * The [day] of this month, counted from its end when negative. A month without it gives what [skip]
 * says: nothing, the nearest day before it, or the nearest day after it (RFC 7529, section 4.1).
 */
internal fun YearMonth.dayOrSkipped(
    day: Int,
    skip: Skip,
): LocalDate? {
    val number = if (day > 0) day else numberOfDays + 1 + day
    return when {
        number in 1..numberOfDays -> firstDay.plusDays(number - 1)
        skip == Skip.Omit -> null
        number > numberOfDays -> if (skip == Skip.Backward) lastDay else lastDay.plusDays(1)
        else -> if (skip == Skip.Backward) firstDay.plusDays(-1) else firstDay
    }
}

/** Whether this is the [nth] of its weekday within [length] days, of which it is number [position]. */
internal fun isNth(
    nth: Int,
    position: Int,
    length: Int,
): Boolean {
    val before = if (nth > 0) position - 1 else length - position
    return before / DAYS_IN_WEEK == (if (nth > 0) nth else -nth) - 1
}
