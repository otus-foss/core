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
 * start [asked], or the series takes the rule [newRule]. [editedDay] is the day that occurrence is
 * seen on afterwards.
 */
internal class SeriesMove(
    private val series: Series,
    private val edited: LocalDateTime,
    movedFrom: LocalDateTime,
    private val asked: LocalDateTime?,
    private val editedDay: LocalDate,
    private val newRule: JsonElement?,
    private val wholeSeries: Boolean,
) {
    private val start = series.start
    private val days = asked?.let { movedFrom.date.daysUntil(it.date) } ?: 0
    private val time = asked?.time ?: start.time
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

    /** When the series starts afterwards. */
    val newStart: LocalDateTime = startDate().atTime(time)

    // The new start then stands for the rule's date that the old start was on, so that date goes.
    private val replaced = start.date.atTime(time).takeIf { stays && newStart.date < start.date }

    /** The rule to write, or null to leave it. A rule this module does not expand is never rewritten. */
    val rule: JsonElement? = if (newRule == null) movedRule() else chosenRule(newRule)

    private fun startDate(): LocalDate {
        val shifted = start.date.plusDays(days)
        return when {
            chosen != null && wholeSeries -> chosen.completedFrom(editedDay).firstDate(shifted, editedDay) ?: shifted
            stays && wholeSeries -> start.date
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
        // The date that goes still takes its place in the count.
        val counted = if (replaced == null) kept else kept.copy(count = kept.count?.plus(1))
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
        val meant = chosen.completedFrom(editedDay)
        return if (chosen.completedFrom(newStart.date) == meant) asked else meant.toJson()
    }

    // Null when the period of [id] has no date in the moved rule.
    private fun movedId(id: LocalDateTime): LocalDateTime? =
        when {
            id == edited && asked != null && series.isAdded(id) -> asked

            shift != null && series.expansion.includes(id) -> shift.dateOf(id.date)?.atTime(time)

            stays && id == start -> newStart

            // An added date at the series' time of day follows the series; others were put there by hand.
            id.time == start.time -> id.date.plusDays(keyDays).atTime(time)

            else -> id
        }

    /**
     * The overrides after the move, without the properties of [changed], which now hold for every
     * occurrence, and without what the series says by itself [after] it. Those on dates the rule no
     * longer gives are dropped. Null when the repeating ends.
     */
    fun overrides(
        changed: Map<String, JsonElement>,
        after: Series,
    ): JsonObject? {
        if (newRule is JsonNull) return null
        val written = (rule as? JsonObject)?.let { RecurrenceRule.fromJson(it) }
        val next = newRule?.let { RuleExpansion(written, newStart) }
        val gone = replaced?.let { it.toJsonText() to JsonObject(mapOf(EXCLUDED to JsonPrimitive(true))) }
        return series.overrides.entries
            .mapNotNull { (id, override) -> movedId(id)?.let { Triple(id, it, override) } }
            .filter { (id, moved, _) -> next == null || !series.expansion.includes(id) || next.includes(moved) }
            .associate { (id, moved, override) ->
                val key = if (moved == id) override.key else moved.toJsonText()
                key to after.ownOf(moved, override.patch.overlaid(changed) - changed.keys)
            }.let { JsonObject(it + listOfNotNull(gone)) }
    }
}
