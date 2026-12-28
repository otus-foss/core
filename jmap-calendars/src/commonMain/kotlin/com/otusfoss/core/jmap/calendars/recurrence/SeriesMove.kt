package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.atTime
import kotlinx.datetime.daysUntil
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Where a series and its overrides go when the occurrence at [edited] moves from [movedFrom] to the
 * start [asked], or the series takes the rule [newRule]. [target] is where that occurrence starts
 * afterwards. A new rule that is not for the [wholeSeries] starts there.
 */
internal class SeriesMove(
    private val series: Series,
    private val edited: LocalDateTime,
    movedFrom: LocalDateTime,
    private val asked: LocalDateTime?,
    private val target: LocalDateTime,
    private val newRule: JsonElement?,
    private val wholeSeries: Boolean,
) {
    private val start = series.start
    private val days = asked?.let { movedFrom.date.daysUntil(it.date) } ?: 0
    private val startsAtTarget = newRule != null && !wholeSeries
    private val time = if (startsAtTarget) target.time else asked?.time ?: start.time
    private val old = series.rule?.takeIf { series.expansion.expands }
    private val chosen = (newRule as? JsonObject)?.let { RecurrenceRule.fromJson(it) }

    // How the old rule's dates follow; null when they cannot, or when a new rule says the dates.
    private val shift =
        old?.takeIf { newRule == null }?.shiftedBy(
            days = days,
            day = if (series.isAdded(edited)) start.date else edited.date,
            start = start.date,
        )

    // A rule that keeps its days, because they cannot move, keeps its overrides on them too.
    private val stays = newRule == null && series.ruleJson != null && shift == null
    private val keyDays = if (stays) 0 else days

    // A rule that keeps its days counts its interval from the start. A move out of step with that leaves
    // the start on its date, and the override there says where the meeting went.
    private val offStep =
        stays && !wholeSeries && edited == start && asked != null && old?.keepsStep(start.date, asked.date) == false

    /** When the series starts afterwards. */
    val newStart: LocalDateTime = startDate().atTime(time)

    // The new start then stands for the rule's date that the old start was on, so that date goes.
    private val replaced = start.date.atTime(time).takeIf { stays && newStart.date < start.date }

    private val gone =
        replaced?.let {
            val excluded = JsonObject(mapOf(EXCLUDED to JsonPrimitive(true)))
            PlacedOverride(it, it, Override(it.toJsonText(), excluded))
        }

    // Moved dates before the new start, which skip put out of step with the interval, so the rule cannot give them.
    private val passed = shift?.let { series.datesBefore(newStart, it) }.orEmpty()

    /** The rule to write, or null to leave it. A rule this module does not expand is never rewritten. */
    val rule: JsonElement? = if (newRule == null) movedRule() else chosenRule(newRule)

    private fun startDate(): LocalDate {
        val shifted = start.date.plusDays(days)
        return when {
            startsAtTarget -> target.date
            chosen != null -> chosen.completedFrom(target.date).firstDate(shifted, target.date) ?: shifted
            offStep || (stays && wholeSeries) -> start.date
            else -> firstMovedDate() ?: shifted
        }
    }

    private fun firstMovedDate(): LocalDate? {
        val moving = shift ?: return null
        return series.expansion
            .from(start)
            .mapNotNull { moving.dateOf(it.date) }
            .firstOrNull(moving.canStart)
    }

    private fun movedDate(date: LocalDate): LocalDate? =
        if (shift == null) date.plusDays(keyDays) else shift.dateOf(date)

    private fun movedRule(): JsonElement? {
        if (old == null) return null
        val kept = shift?.let { old.orPinned(it.rule, newStart.date) } ?: old
        // The date that goes still takes its place in the count, and those before the start give up theirs.
        val counted = kept.copy(count = kept.count?.plus(listOfNotNull(replaced).size - passed.size))
        val ends = counted.count != null || counted.until != null
        val last = if (ends && (newStart != start || kept != old)) lastMovedDate() else null
        val ending = last?.let { counted.reaching(it) } ?: counted
        return ending.takeIf { it != old }?.toJson()
    }

    /**
     * This rule, ending so that it still gives [last]. An end moves there. A count stays, unless it
     * runs out before: months and years differ in length, so a moved rule can give dates in periods
     * the old one skipped.
     */
    private fun RecurrenceRule.reaching(last: LocalDate): RecurrenceRule {
        val counts = count != null && RuleExpansion(this, newStart).from(newStart).last().date >= last
        return if (counts) this else copy(count = null, until = last.atTime(time))
    }

    private fun lastMovedDate(): LocalDate? =
        series.expansion
            .from(start)
            .mapNotNull { movedDate(it.date) }
            .lastOrNull()

    // A new rule leaves parts to the date it was chosen on, which the new start may not say.
    private fun chosenRule(asked: JsonElement): JsonElement {
        if (chosen == null || !wholeSeries) return asked
        val meant = chosen.completedFrom(target.date)
        return if (chosen.completedFrom(newStart.date) == meant) asked else meant.toJson()
    }

    // Null when the period of [id] has no date in the moved rule.
    private fun movedId(id: LocalDateTime): LocalDateTime? =
        when {
            id == edited && (startsAtTarget || (asked != null && series.isAdded(id))) -> target

            // Only a start the user set takes added dates along.
            asked == null && series.isAdded(id) -> id

            shift != null && series.expansion.includes(id) -> shift.dateOf(id.date)?.atTime(time)

            stays && id == start -> newStart

            // An added date at the series' time of day follows the series; others were put there by hand.
            id.time == start.time -> id.date.plusDays(keyDays).atTime(time)

            else -> id
        }

    /**
     * The overrides after the move, without the properties of [changed], which now hold for every
     * occurrence, and without what the series says by itself [after] it. One with a start of its own
     * keeps the [timing] it had. Those on dates the rule no longer gives are dropped. Null when the
     * repeating ends.
     *
     * Throws [IllegalArgumentException] when two meetings would get one date, since a series keeps
     * only one for each.
     */
    fun overrides(
        changed: Map<String, JsonElement>,
        timing: Map<String, JsonElement>,
        after: Series,
    ): JsonObject? {
        if (newRule is JsonNull) return null
        val written = (rule as? JsonObject)?.let { RecurrenceRule.fromJson(it) }
        val next = newRule?.let { RuleExpansion(written, newStart) }
        // A series that becomes whole days has each of them start at midnight, also one added at another time.
        val whole = after.event.allDay && !series.event.allDay
        val placed =
            series.overrides
                .mapNotNull { (id, override) ->
                    movedId(id)?.let { PlacedOverride(id, if (whole) it.date.atTime(time) else it, override) }
                }.filter { next == null || !series.expansion.includes(it.id) || it.isGivenBy(next) }
        val given = after.expansion.takeIf { newRule == null || asked != null }
        val dates =
            (placed + passed.filter { it.id !in series.overrides } + listOfNotNull(gone))
                // An added date on a date of the rule takes the place of that meeting. The edited one of a new
                // rule does so on purpose.
                .withOwnDates { series.isAdded(it.id) && (newRule == null || it.id != edited) && it.isOn(given) }
                .written(after, timing, changed)
        return JsonObject(if (offStep) dates.startingAt(series.keyOf(newStart), target) else dates)
    }

    // Where a new rule starts, the edited occurrence takes the place of the old rule's.
    private fun PlacedOverride.isGivenBy(next: RuleExpansion): Boolean =
        next.includes(moved) && (id == edited || !startsAtTarget || moved != newStart)
}
