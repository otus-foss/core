package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.number
import kotlinx.datetime.plus

/**
 * The dates a rule puts into each of its periods: a day, a week, a month, or a year, every
 * interval-th one from the start's own, which is period 0 (RFC 5545, section 3.3.10, RFC 7529, and
 * JSCalendar, section 4.3.3.1). A rule has no times of day here, so every date is at the start's.
 */
internal class RuleDates(
    written: RecurrenceRule,
    private val start: LocalDate,
) {
    private val rule = written.completedFrom(start).withoutRepeatedValues()
    private val firstWeek = start.weekStart(rule.firstDayOfWeek)

    // BYDAY's numbers count within the month, unless a yearly rule names none (RFC 5545, note 2).
    private val nthOfYear = rule.frequency == Frequency.Yearly && rule.byMonth.isEmpty()

    /** The period that [date] falls into; negative before the start's. */
    fun periodOf(date: LocalDate): Long =
        when (rule.frequency) {
            Frequency.Daily -> (date.toEpochDays() - start.toEpochDays()).floorDiv(rule.interval)
            Frequency.Weekly -> (date.toEpochDays() - firstWeek.toEpochDays()).floorDiv(DAYS_IN_WEEK * rule.interval)
            Frequency.Monthly -> (date.monthIndex() - start.monthIndex()).floorDiv(rule.interval).toLong()
            Frequency.Yearly -> (date.year - start.year).floorDiv(rule.interval).toLong()
            else -> 0L
        }

    /** The dates of [period] in order. A skipped date can fall just outside of it. */
    fun datesIn(period: Long): List<LocalDate> {
        val step = period * rule.interval
        val dates =
            when (rule.frequency) {
                Frequency.Daily -> listOf(start.plus(step, DateTimeUnit.DAY)).filter(::isKept)
                Frequency.Weekly -> daysFrom(firstWeek.plus(step, DateTimeUnit.WEEK), DAYS_IN_WEEK).filter(::isKept)
                Frequency.Monthly -> monthDates(monthAt(start.monthIndex() + step.toInt()))
                Frequency.Yearly -> yearDates(start.year + step.toInt())
                else -> emptyList()
            }
        return dates.distinct().sorted().atSetPositions()
    }

    /**
     * How many dates each period after the first holds, when that never varies, so a counted series
     * can pass over them without listing them. Null otherwise.
     */
    val perPeriod: Long?
        get() {
            val limits = listOf(rule.bySetPosition, rule.byMonth, rule.byMonthDay, rule.byYearDay)
            return when {
                limits.any { it.isNotEmpty() } -> {
                    null
                }

                rule.frequency == Frequency.Daily && rule.byDay.isEmpty() -> {
                    1
                }

                rule.frequency == Frequency.Weekly -> {
                    rule.byDay
                        .distinctBy { it.day }
                        .size
                        .toLong()
                }

                else -> {
                    null
                }
            }
        }

    private fun monthDates(month: YearMonth): List<LocalDate> {
        if (rule.byMonth.isNotEmpty() && month.month.number !in rule.byMonth) return emptyList()
        val days =
            if (rule.byMonthDay.isEmpty()) {
                daysFrom(month.firstDay, month.numberOfDays)
            } else {
                rule.byMonthDay.mapNotNull { month.dayOrSkipped(it, rule.skip) }
            }
        return days.filter(::isOnWeekday)
    }

    private fun yearDates(year: Int): List<LocalDate> {
        val newYear = LocalDate(year, 1, 1)
        val length = lengthOfYear(year)
        return when {
            // The dates of the weeks first, since `isKept` narrows them by the year day too.
            rule.byWeekNo.isNotEmpty() -> {
                weekDates(year).filter(::isKept)
            }

            rule.byYearDay.isNotEmpty() -> {
                rule.byYearDay
                    .map { if (it > 0) it else length + 1 + it }
                    .filter { it in 1..length }
                    .map { newYear.plusDays(it - 1) }
                    .filter(::isKept)
            }

            rule.byMonth.isNotEmpty() -> {
                rule.byMonth.flatMap { monthDates(YearMonth(year, it)) }
            }

            else -> {
                daysFrom(newYear, length).filter(::isOnWeekday)
            }
        }
    }

    // Week 1 is the first with at least four days in the year, so it is the week that holds 4 January.
    private fun weekDates(year: Int): List<LocalDate> {
        val first = LocalDate(year, 1, FOURTH).weekStart(rule.firstDayOfWeek).toEpochDays()
        val next = LocalDate(year + 1, 1, FOURTH).weekStart(rule.firstDayOfWeek).toEpochDays()
        val weeks = ((next - first) / DAYS_IN_WEEK).toInt()
        return rule.byWeekNo
            .map { if (it > 0) it else weeks + 1 + it }
            .filter { it in 1..weeks }
            .flatMap { daysFrom(LocalDate.fromEpochDays(first + (it - 1) * DAYS_IN_WEEK), DAYS_IN_WEEK) }
    }

    /** Whether the parts that only narrow a set of days keep [date]. */
    private fun isKept(date: LocalDate): Boolean {
        val monthLength = YearMonth(date.year, date.month).numberOfDays
        val yearLength = lengthOfYear(date.year)
        return isListed(rule.byMonth, date.month.number) &&
            isListed(rule.byMonthDay, date.day, date.day - monthLength - 1) &&
            isListed(rule.byYearDay, date.dayOfYear, date.dayOfYear - yearLength - 1) &&
            isOnWeekday(date)
    }

    private fun isListed(
        values: List<Int>,
        fromStart: Int,
        fromEnd: Int = fromStart,
    ): Boolean = values.isEmpty() || fromStart in values || fromEnd in values

    private fun isOnWeekday(date: LocalDate): Boolean {
        if (rule.byDay.isEmpty()) return true
        val position = if (nthOfYear) date.dayOfYear else date.day
        val length = if (nthOfYear) lengthOfYear(date.year) else YearMonth(date.year, date.month).numberOfDays
        return rule.byDay.any { (day, nth) -> day == date.dayOfWeek && (nth == null || isNth(nth, position, length)) }
    }

    private fun List<LocalDate>.atSetPositions(): List<LocalDate> {
        if (rule.bySetPosition.isEmpty()) return this
        return rule.bySetPosition
            .mapNotNull { getOrNull(if (it > 0) it - 1 else size + it) }
            .distinct()
            .sorted()
    }
}

/**
 * This rule with what it leaves to the [start] filled in, such as a weekly rule's weekday
 * (JSCalendar, section 4.3.3.1).
 */
internal fun RecurrenceRule.completedFrom(start: LocalDate): RecurrenceRule =
    when (frequency) {
        Frequency.Weekly -> {
            if (byDay.isEmpty()) copy(byDay = listOf(NDay(start.dayOfWeek))) else this
        }

        Frequency.Monthly -> {
            if (byDay.isEmpty() && byMonthDay.isEmpty()) copy(byMonthDay = listOf(start.day)) else this
        }

        Frequency.Yearly -> {
            completedYearFrom(start)
        }

        else -> {
            this
        }
    }

// A list may name a value many times over, and each time would list its dates again.
private fun RecurrenceRule.withoutRepeatedValues(): RecurrenceRule =
    copy(
        byMonth = byMonth.distinct(),
        byMonthDay = byMonthDay.distinct(),
        byYearDay = byYearDay.distinct(),
        byWeekNo = byWeekNo.distinct(),
    )

private fun RecurrenceRule.completedYearFrom(start: LocalDate): RecurrenceRule {
    if (byYearDay.isNotEmpty()) return this
    val needsMonth = byMonth.isEmpty() && byWeekNo.isEmpty() && (byMonthDay.isNotEmpty() || byDay.isEmpty())
    val unnamed = byMonthDay.isEmpty() && byDay.isEmpty()
    return copy(
        byMonth = if (needsMonth) listOf(start.month.number) else byMonth,
        byMonthDay = if (unnamed && byWeekNo.isEmpty()) listOf(start.day) else byMonthDay,
        byDay = if (unnamed && byWeekNo.isNotEmpty()) listOf(NDay(start.dayOfWeek)) else byDay,
    )
}

private fun daysFrom(
    first: LocalDate,
    count: Int,
): List<LocalDate> = List(count) { first.plusDays(it) }

private fun lengthOfYear(year: Int): Int = LocalDate(year, MONTHS_IN_YEAR, LAST_OF_DECEMBER).dayOfYear

private const val FOURTH = 4
private const val LAST_OF_DECEMBER = 31
