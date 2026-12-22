package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.text
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.atTime
import kotlinx.datetime.daysUntil
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * The patch that puts [changes] on every occurrence of this series. [changes] is written for the
 * occurrence at [recurrenceId]. Its new `start` moves the series by the days between [movedFrom] and
 * it, to its time of day; [shown] is where that occurrence starts now, so the same start moves nothing.
 * With [wholeSeries], a rule whose days cannot move keeps the series on its dates.
 */
internal fun Series.rewritten(
    recurrenceId: LocalDateTime,
    changes: JsonObject,
    shown: LocalDateTime,
    movedFrom: LocalDateTime,
    wholeSeries: Boolean,
): JsonObject {
    require(changes.keys.none(::isDerived)) { "a rule changes as a whole, and overrides follow by themselves" }
    val written = changes[START]?.let { requireNotNull(changes.text(START)?.toLocalDateTimeOrNull()) { "bad start" } }
    val asked = written?.takeIf { it != shown }
    val shifted = asked?.let { start.date.plusDays(movedFrom.date.daysUntil(it.date)).atTime(it.time) } ?: start
    val fixed = wholeSeries && changes[RULE] == null && keepsDays(shifted.date)
    val newStart = if (fixed) start.date.atTime(shifted.time) else shifted
    val move = Move(this, newStart, changes[RULE])
    val others = changes - RULE - START
    val onAll = if (asked == null) others else others + (START to JsonPrimitive(newStart.toJsonText()))
    val patch = basePatch(recurrenceId, JsonObject(if (newStart == start) others else onAll))
    move.rule?.let { patch[RULE] = it }
    val moved = move.overrides(onAll)
    if (moved != event.json[OVERRIDES] && (moved.isNotEmpty() || overrides.isNotEmpty())) {
        patch[OVERRIDES] = if (moved.isEmpty()) JsonNull else moved
    }
    return JsonObject(patch)
}

private fun isDerived(key: String): Boolean {
    val name = tokensOf(key).firstOrNull()
    return name == OVERRIDES || name == RECURRENCE_ID || (name == RULE && key != RULE)
}

// A path the stored event has no parent for, because only an override has it, sets the whole property.
private fun Series.basePatch(
    recurrenceId: LocalDateTime,
    changes: JsonObject,
): MutableMap<String, JsonElement> {
    val missing =
        changes
            .filter { (key, value) -> event.json.patched(mapOf(key to value)) == null }
            .map { tokensOf(it.key).first() }
            .toSet()
    val target = occurrence(recurrenceId).let { requireNotNull(it.patched(changes)) { "the changes do not fit" } }
    val patch = changes.filterKeys { tokensOf(it).firstOrNull() !in missing }.toMutableMap()
    missing.forEach { patch[it] = target[it] ?: JsonNull }
    return patch
}

// Whether the rule stays on its days when the start moves to [date], as the last weekday of a month must.
private fun Series.keepsDays(date: LocalDate): Boolean =
    ruleJson != null && rule?.takeIf { expansion.expands }?.movedTo(start.date, date) == null

/** How a series' rule and override ids follow its move to [newStart], or to a rule [asked] for. */
private class Move(
    private val series: Series,
    private val newStart: LocalDateTime,
    private val asked: JsonElement?,
) {
    private val start = series.start
    private val days = start.date.daysUntil(newStart.date)
    private val old = series.rule?.takeIf { series.expansion.expands }
    private val turned = old?.takeIf { asked == null }?.movedTo(start.date, newStart.date)

    // A rule that keeps its days, because they cannot move, keeps its overrides on them too.
    private val stays = asked == null && series.ruleJson != null && turned == null
    private val keyDays = if (stays) 0 else days

    // The new start then stands for the rule's date that the old start was on, so that date goes.
    private val replaced = start.date.atTime(newStart.time).takeIf { stays && newStart.date < start.date }

    /** The rule to write, or null to leave it. A rule this module does not expand is never rewritten. */
    val rule: JsonElement? = asked ?: movedRule()

    private fun movedRule(): JsonElement? {
        if (old == null) return null
        val kept = turned ?: old
        val last = kept.until?.takeIf { newStart != start }?.let { series.expansion.from(start).lastOrNull() }
        val ending = last?.let { kept.copy(until = it.date.plusDays(keyDays).atTime(newStart.time)) } ?: kept
        return ending.takeIf { it != old }?.toJson()
    }

    // An override follows the series when it is at the series' time of day; others were added by hand.
    private fun movedId(id: LocalDateTime): LocalDateTime =
        when {
            id == start -> newStart
            id.time == start.time -> id.date.plusDays(keyDays).atTime(newStart.time)
            else -> id
        }

    /**
     * The overrides after the move, without the properties of [changed], which now hold for every
     * occurrence. With a new rule, those on dates it no longer gives are dropped.
     */
    fun overrides(changed: Map<String, JsonElement>): JsonObject {
        if (asked is JsonNull) return JsonObject(emptyMap())
        val readable = (asked as? JsonObject)?.let { RecurrenceRule.fromJson(it) }
        val next = if (asked == null) null else RuleExpansion(readable, newStart)
        val gone = replaced?.let { it.toJsonText() to JsonObject(mapOf(EXCLUDED to JsonPrimitive(true))) }
        return series.overrides.entries
            .map { (id, override) -> Triple(id, movedId(id), override) }
            .filter { (id, moved, _) -> next == null || !series.expansion.includes(id) || next.includes(moved) }
            .associate { (id, moved, override) ->
                val key = if (moved == id) override.key else moved.toJsonText()
                key to JsonObject(override.patch.overlaid(changed) - changed.keys)
            }.let { JsonObject(it + listOfNotNull(gone)) }
    }
}

/**
 * This series as if it started at the occurrence at [id], with the same occurrences from there on:
 * the rule keeps what the old start gave it, its `count` loses what came before, and earlier
 * overrides go. Without [keepsRule] a new rule follows, so it starts at [id] itself.
 */
internal fun Series.restartedAt(
    id: LocalDateTime,
    keepsRule: Boolean,
): Series {
    val old = rule?.takeIf { expansion.expands }
    // A date that skip moved into the next month would shift every step of a longer interval.
    val anchor =
        old?.let {
            if (keepsRule) {
                expansion.from(id).firstOrNull { date ->
                    it.keepsStep(start, date)
                }
            } else {
                id
            }
        }
    val newStart = anchor ?: id
    val json = event.json.toMutableMap()
    json[START] = JsonPrimitive(newStart.toJsonText())
    if (old != null) {
        val next = anchor?.let { old.startingAt(it, start, expansion.before(it).count()) }
        if (next == null) json.remove(RULE) else json[RULE] = next.toJson()
    }
    // The rule cannot give the dates before its new start, so those stay as added dates.
    val passed = if (old == null) emptySequence() else expansion.from(id).takeWhile { it != anchor }
    val added = passed.filter { it != newStart && it !in overrides }
    val later = overrides.filterKeys { it >= id }.values.associate { it.key to it.patch }
    val kept = added.associate { it.toJsonText() to JsonObject(emptyMap()) } + later
    if (kept.isEmpty()) json.remove(OVERRIDES) else json[OVERRIDES] = JsonObject(kept)
    return Series(CalendarEvent(JsonObject(json)), newStart)
}

private fun RecurrenceRule.startingAt(
    newStart: LocalDateTime,
    oldStart: LocalDateTime,
    passed: Int,
): RecurrenceRule {
    // A start that skip moved, such as 28 February for the 31st, must not become the rule's day.
    val completed = completedFrom(oldStart.date)
    val pinned = if (completed == completedFrom(newStart.date)) this else completed
    return pinned.copy(count = count?.minus(passed))
}

private fun RecurrenceRule.keepsStep(
    start: LocalDateTime,
    date: LocalDateTime,
): Boolean =
    when (frequency) {
        Frequency.Monthly -> (date.date.monthIndex() - start.date.monthIndex()) % interval == 0
        Frequency.Yearly -> (date.year - start.year) % interval == 0
        else -> true
    }
