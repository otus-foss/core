package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.number

/** The span one step of a [RecurrenceRule] covers, longest first. */
public enum class Frequency { Yearly, Monthly, Weekly, Daily, Hourly, Minutely, Secondly }

/** What happens to a date that does not exist, such as 30 February (RFC 7529). */
public enum class Skip { Omit, Backward, Forward }

/**
 * A weekday of a rule. [nthOfPeriod] picks one of them in the month or year, counted from the end
 * when negative, so -1 is the last one.
 */
public data class NDay(
    public val day: DayOfWeek,
    public val nthOfPeriod: Int? = null,
)

/**
 * How a series repeats: JSCalendar's `RecurrenceRule`, with the meaning of `RRULE` in RFC 5545 and
 * RFC 7529. It holds only the parts this module expands. A rule with any other part does not read at
 * all; see [fromJson].
 */
public data class RecurrenceRule(
    public val frequency: Frequency,
    public val interval: Int = 1,
    public val byDay: List<NDay> = emptyList(),
    public val byMonthDay: List<Int> = emptyList(),
    public val byMonth: List<Int> = emptyList(),
    public val byYearDay: List<Int> = emptyList(),
    public val byWeekNo: List<Int> = emptyList(),
    public val bySetPosition: List<Int> = emptyList(),
    public val count: Int? = null,
    public val until: LocalDateTime? = null,
    public val firstDayOfWeek: DayOfWeek = DayOfWeek.MONDAY,
    public val skip: Skip = Skip.Omit,
) {
    /**
     * Whether a form that offers every day, week, month, and year can make this rule for a series
     * that starts at [start]. Such a rule has no end and skips nothing. Only a weekly one names days,
     * which include the start's. Parts that only repeat the start's date, as some servers write them,
     * do not count against it.
     */
    public fun isPlain(start: LocalDateTime): Boolean {
        val endless = interval == 1 && count == null && until == null
        val unpicked = byYearDay.isEmpty() && byWeekNo.isEmpty() && bySetPosition.isEmpty()
        return endless && unpicked && repeats(start.date)
    }

    private fun repeats(start: LocalDate): Boolean =
        when (frequency) {
            Frequency.Daily -> byDay.isEmpty() && byMonth.isEmpty() && byMonthDay.isEmpty()
            Frequency.Weekly -> byMonth.isEmpty() && byMonthDay.isEmpty() && namesWeekdaysWith(start.dayOfWeek)
            Frequency.Monthly -> byDay.isEmpty() && byMonth.isEmpty() && repeatsDayOf(start)
            Frequency.Yearly -> byDay.isEmpty() && repeatsMonthOf(start) && repeatsDayOf(start)
            else -> false
        }

    private fun namesWeekdaysWith(day: DayOfWeek): Boolean =
        byDay.all { it.nthOfPeriod == null } && (byDay.isEmpty() || NDay(day) in byDay)

    private fun repeatsMonthOf(start: LocalDate): Boolean = byMonth.isEmpty() || byMonth == listOf(start.month.number)

    // A skip rule moves a date only when some month or year lacks it.
    private fun repeatsDayOf(start: LocalDate): Boolean {
        val sameDay = byMonthDay.isEmpty() || byMonthDay == listOf(start.day)
        val alwaysThere = start.day <= SHORTEST_MONTH || (frequency == Frequency.Yearly && !start.isLeapDay())
        return sameDay && (skip == Skip.Omit || alwaysThere)
    }

    public companion object
}
