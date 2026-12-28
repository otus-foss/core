package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.atTime

/**
 * The local date-times a series falls on by its rule: its start, which is always the first, then
 * what the rule adds, up to its count or until. A rule that repeats within a day, and no rule at
 * all, give only the start.
 */
internal class RuleExpansion(
    private val rule: RecurrenceRule?,
    private val start: LocalDateTime,
) {
    private val dates = rule?.takeIf { it.frequency <= Frequency.Daily }?.let { RuleDates(it, start.date) }

    /** Whether there is a rule this expands. */
    val expands: Boolean get() = dates != null

    /** The occurrences on [from] to [to], in order. It jumps to [from] where the rule allows. */
    fun between(
        from: LocalDate,
        to: LocalDate,
    ): Sequence<LocalDateTime> =
        sequence {
            if (start.date in from..to) yield(start)
            if (dates != null && from <= to) yieldAll(added(dates, from, to))
        }

    fun includes(id: LocalDateTime): Boolean = between(id.date, id.date).any { it == id }

    /** The occurrences earlier than [id]. */
    fun before(id: LocalDateTime): Sequence<LocalDateTime> = between(start.date, id.date).takeWhile { it < id }

    /** The occurrences from [id] on. It is lazy, since a rule need not end. */
    fun from(id: LocalDateTime): Sequence<LocalDateTime> = between(id.date, LAST_DATE).filter { it >= id }

    // What the rule adds after the start, which it may generate again.
    private fun added(
        dates: RuleDates,
        from: LocalDate,
        to: LocalDate,
    ): Sequence<LocalDateTime> {
        val (first, seen) = skipTo(dates, from)
        val last = dates.periodOf(to) + 1
        val left = rule?.count?.let { (it - seen).coerceAtLeast(0).toInt() } ?: Int.MAX_VALUE
        val until = rule?.until
        return generateSequence(first) { it + 1 }
            .takeWhile { it <= last }
            .flatMap { dates.datesIn(it) }
            .withoutRepeats()
            .filter { it > start.date }
            .map { it.atTime(start.time) }
            .takeWhile { until == null || it <= until }
            .take(left)
            .takeWhile { it.date <= to }
            .filter { it.date >= from }
    }

    /**
     * The period to start reading at for [from], and how many occurrences lie before it. That is one
     * period early, since a skipped date can fall outside its own. A count that cannot be worked out
     * starts at the beginning.
     */
    private fun skipTo(
        dates: RuleDates,
        from: LocalDate,
    ): Pair<Long, Long> {
        val target = (dates.periodOf(from) - 1).coerceAtLeast(0)
        val each = if (rule?.count == null) 0 else dates.perPeriod
        if (target == 0L || each == null) return 0L to 1L
        val inFirst = dates.datesIn(0).count { it > start.date }
        return target to 1 + inFirst + (target - 1) * each
    }
}

/** These dates, which come in order, without repeats. Only the last one is kept, however long the series. */
private fun Sequence<LocalDate>.withoutRepeats(): Sequence<LocalDate> =
    sequence {
        var last: LocalDate? = null
        this@withoutRepeats.forEach { date ->
            if (date != last) yield(date)
            last = date
        }
    }

// The last date JSCalendar can write, where a search without an end gives up.
private val LAST_DATE = LocalDate.parse("9999-12-31")
