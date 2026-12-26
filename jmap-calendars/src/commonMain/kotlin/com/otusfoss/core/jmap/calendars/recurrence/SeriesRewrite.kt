package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.PARTICIPANT_DEPTH
import com.otusfoss.core.jmap.calendars.patchEntries
import com.otusfoss.core.jmap.calendars.text
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * The patch that puts [changes] on every occurrence of this series. [changes] is written for the
 * occurrence at [recurrenceId]. Its new `start` moves the series by the days between [movedFrom] and
 * it, to its time of day; [shown] is where that occurrence starts now, so the same start moves nothing.
 * With [wholeSeries], a rule whose days cannot move keeps the series on its dates, and a new rule
 * starts on its first date. Without it, a new rule starts where that occurrence does.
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
    // People go by person and not by path, so they are done before the rest.
    val peopled = withPeople(recurrenceId, changes)
    val move =
        SeriesMove(peopled, recurrenceId, movedFrom, asked, asked ?: shown, changes[RULE], wholeSeries)
    // The occurrence's start is in its own zone and kind of day, so where it leads, those hold for all too.
    val leads = asked != null || (changes[RULE] != null && !wholeSeries)
    val own = if (leads) timingOf(recurrenceId) else emptyMap()
    val wanted = changes.filterKeys { tokensOf(it).firstOrNull() != PARTICIPANTS } - RULE - START
    val others = own + wanted
    val newStart = START to JsonPrimitive(move.newStart.toJsonText())
    val patch = peopled.basePatch(recurrenceId, JsonObject(if (move.newStart == start) others else others + newStart))
    patch += patchEntries(PARTICIPANTS, event.json[PARTICIPANTS], peopled.event.json[PARTICIPANTS], PARTICIPANT_DEPTH)
    move.rule?.let { patch[RULE] = it }
    val after = CalendarEvent(requireNotNull(event.json.patched(patch)) { "the changes do not fit" })
    // Only a start the user set takes moved occurrences back to the series' time.
    val changed = if (asked == null) wanted else others + newStart
    val before = own.mapValues { (key, _) -> event.json[key] ?: JsonNull }
    patch += overrideEntries(event.json[OVERRIDES], move.overrides(changed, before, Series(after, move.newStart)))
    return JsonObject(patch)
}

// The zone, kind of day, and length that the occurrence has for itself.
private fun Series.timingOf(recurrenceId: LocalDateTime): Map<String, JsonElement> {
    val own = occurrence(recurrenceId)
    return (TIMING - START).filter { own[it] != event.json[it] }.associateWith { own[it] ?: JsonNull }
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

/**
 * This series as if it started at the occurrence at [id], with the same occurrences from there on:
 * the rule keeps what the old start gave it, its `count` loses what came before, and earlier
 * overrides go.
 */
internal fun Series.restartedAt(id: LocalDateTime): Series {
    val old = rule?.takeIf { expansion.expands }
    // A date that skip moved into the next month would shift every step of a longer interval.
    val anchor = old?.let { expansion.from(id).firstOrNull { date -> it.keepsStep(start.date, date.date) } }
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
    val kept = added.associate { it.toJsonText() to JsonObject(emptyMap()) } + overridesFrom(id)
    if (kept.isEmpty()) json.remove(OVERRIDES) else json[OVERRIDES] = JsonObject(kept)
    return Series(CalendarEvent(JsonObject(json)), newStart)
}

/** This series with its rule and start, and only the overrides from [id] on. */
internal fun Series.withOverridesFrom(id: LocalDateTime): Series =
    Series(CalendarEvent(JsonObject(event.json + (OVERRIDES to JsonObject(overridesFrom(id))))), start)

private fun Series.overridesFrom(id: LocalDateTime): Map<String, JsonObject> =
    overrides.filterKeys { it >= id }.values.associate { it.key to it.patch }

private fun RecurrenceRule.startingAt(
    newStart: LocalDateTime,
    oldStart: LocalDateTime,
    passed: Int,
): RecurrenceRule {
    // A start that skip moved, such as 28 February for the 31st, must not become the rule's day.
    val pinned = orPinned(completedFrom(oldStart.date), newStart.date)
    return pinned.copy(count = count?.minus(passed))
}
