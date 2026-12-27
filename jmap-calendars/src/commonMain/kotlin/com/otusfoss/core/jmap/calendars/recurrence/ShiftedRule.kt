package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

/** A rule after a move: [rule] gives the new dates, and [dateOf] says where an old one goes. */
internal class ShiftedRule(
    val rule: RecurrenceRule,
    /** Null when the period of the old date has none in [rule]. */
    val dateOf: (LocalDate) -> LocalDate?,
    /** Whether a series with [rule] can start on a date without shifting the periods of its interval. */
    val canStart: (LocalDate) -> Boolean = { true },
)

/**
 * This rule, of a series from [start], after its occurrence on [day] moved by [days]; null when its
 * days cannot move. Months and years differ in length, so a monthly or yearly rule takes the new day
 * or weekday of the moved occurrence, and each date goes to the new rule's date in its own period.
 */
internal fun RecurrenceRule.shiftedBy(
    days: Int,
    day: LocalDate,
    start: LocalDate,
): ShiftedRule? =
    when {
        days == 0 -> ShiftedRule(this, { it })
        frequency == Frequency.Daily || frequency == Frequency.Weekly -> turnedTo(days, start)
        else -> redatedBy(days, day, start)
    }

private fun RecurrenceRule.turnedTo(
    days: Int,
    start: LocalDate,
): ShiftedRule? = movedTo(start, start.plusDays(days))?.let { moved -> ShiftedRule(moved, { it.plusDays(days) }) }

// A date that skip moved does not show the rule's day, and then the start does.
private fun RecurrenceRule.redatedBy(
    days: Int,
    day: LocalDate,
    start: LocalDate,
): ShiftedRule? {
    val completed = completedFrom(start)
    return sequenceOf(day, start).firstNotNullOfOrNull { from ->
        val to = from.plusDays(days)
        completed.movedTo(from, to)?.let { completed.periodShift(it, from, to, start) }
    }
}

// The date of [moved] in the period that is as far from [to]'s as the old date's is from [from]'s.
private fun RecurrenceRule.periodShift(
    moved: RecurrenceRule,
    from: LocalDate,
    to: LocalDate,
    start: LocalDate,
): ShiftedRule {
    val before = RuleDates(this, from)
    val after = RuleDates(moved, to)
    val dateOf = { date: LocalDate ->
        // A date that skip moved belongs to the period beside the one it falls into.
        val near = before.periodOf(date)
        val shifted = date.plusDays(from.daysUntil(to))
        val period = sequenceOf(near, near - 1, near + 1).firstOrNull { date in before.datesIn(it) }
        if (period == null) {
            // The start of a series is one of its dates also where the rule does not give it.
            shifted.takeIf { date == start }
        } else {
            val dates = after.datesIn(period)
            shifted.takeIf { it in dates } ?: dates.getOrNull(before.datesIn(period).indexOf(date))
        }
    }
    return ShiftedRule(moved, dateOf, canStart = { moved.keepsStep(to, it) })
}

/** The first date from [from] on that this rule gives when its intervals count from [anchor]. */
internal fun RecurrenceRule.firstDate(
    from: LocalDate,
    anchor: LocalDate,
): LocalDate? {
    val dates = RuleDates(this, anchor)
    return generateSequence(dates.periodOf(from) - 1) { it + 1 }
        .take(SEARCHED_PERIODS)
        .flatMap { dates.datesIn(it) }
        .firstOrNull { it >= from && keepsStep(anchor, it) }
}

/** Whether [date] is in step with [anchor], which a date that skip pushed into the next month is not. */
internal fun RecurrenceRule.keepsStep(
    anchor: LocalDate,
    date: LocalDate,
): Boolean =
    when (frequency) {
        Frequency.Monthly -> (date.monthIndex() - anchor.monthIndex()) % interval == 0
        Frequency.Yearly -> (date.year - anchor.year) % interval == 0
        else -> true
    }

/** This rule, or [meant] where [start] would fill in other parts than [meant] has. */
internal fun RecurrenceRule.orPinned(
    meant: RecurrenceRule,
    start: LocalDate,
): RecurrenceRule = if (completedFrom(start) == meant) this else meant

// No rule that gives any date leaves this many periods empty in a row.
private const val SEARCHED_PERIODS = 400
