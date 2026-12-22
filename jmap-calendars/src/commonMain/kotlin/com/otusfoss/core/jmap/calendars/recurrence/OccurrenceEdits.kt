package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * The `/set` patch that applies [changes] to the occurrence at [recurrenceId] alone. [changes] is a
 * PatchObject written for that occurrence, such as `{"title": "Retro"}` or a new `start`. A value
 * that is the series' own again leaves the override, so later changes of the series reach it. Empty
 * when nothing changes.
 *
 * Throws [IllegalArgumentException] for a property one occurrence cannot have of its own, such as
 * `recurrenceRule` or `calendarIds`, for a path that does not fit the occurrence, and when the series
 * has no occurrence at [recurrenceId].
 */
public fun CalendarEvent.patchedOccurrence(
    recurrenceId: LocalDateTime,
    changes: JsonObject,
): JsonObject {
    val series = series()
    require(series.has(recurrenceId)) { "no occurrence at $recurrenceId" }
    require(changes.keys.none(::isFixed)) { "one occurrence cannot change these: ${changes.keys.filter(::isFixed)}" }
    val instance = series.instance(recurrenceId)
    val written = series.overrides[recurrenceId]?.patch.orEmpty()
    val merged =
        (written - EXCLUDED)
            .overlaid(changes)
            .filterNot { (key, value) -> key in changes && instance.holds(key, value) }
    require(instance.patched(merged) != null) { "a path of the changes does not fit the occurrence" }
    if (merged == written) return JsonObject(emptyMap())
    return JsonObject(mapOf(series.overrideEntry(recurrenceId, JsonObject(merged))))
}

/**
 * The `/set` patch that removes the occurrence at [recurrenceId]. An occurrence the rule gives is
 * marked as excluded, and one that an override added is taken out. It counts toward the rule's
 * `count` either way.
 *
 * Throws [IllegalArgumentException] when the series has no occurrence at [recurrenceId].
 */
public fun CalendarEvent.excludedOccurrence(recurrenceId: LocalDateTime): JsonObject {
    val series = series()
    require(series.has(recurrenceId)) { "no occurrence at $recurrenceId" }
    // A rule this module does not expand may give the date on the server, so it is excluded there.
    val added = !series.expansion.includes(recurrenceId) && (series.ruleJson == null || series.expansion.expands)
    val override = if (added) null else JsonObject(mapOf(EXCLUDED to JsonPrimitive(true)))
    return JsonObject(mapOf(series.overrideEntry(recurrenceId, override)))
}

/**
 * The `/set` patch that ends the series before the occurrence at [recurrenceId]: the rule ends with
 * the last occurrence before it, in place of any `count`, and later overrides go. Null when nothing
 * would be left, so the event is destroyed instead.
 *
 * A rule this module does not expand stays as it is, and only overrides go.
 *
 * Throws [IllegalArgumentException] when the series has no occurrence at [recurrenceId].
 */
public fun CalendarEvent.endedBefore(recurrenceId: LocalDateTime): JsonObject? {
    val series = series()
    require(series.has(recurrenceId)) { "no occurrence at $recurrenceId" }
    val ruled = series.expansion.before(recurrenceId).toList()
    val kept = series.overrides.filterKeys { it < recurrenceId }
    val shows = kept.values.any { !it.excluded } || ruled.any { it !in series.overrides }
    return if (shows) series.endPatch(ruled.lastOrNull(), kept) else null
}

/**
 * Ends the rule at [last], the last occurrence it gives before the split, and keeps the overrides in
 * [kept]. Without a [last], only added dates are left, and the series' start is excluded.
 */
private fun Series.endPatch(
    last: LocalDateTime?,
    kept: Map<LocalDateTime, Override>,
): JsonObject {
    val patch = linkedMapOf<String, JsonElement>()
    val ending = rule?.takeIf { expansion.expands }
    if (ending != null) patch[RULE] = last?.let { ending.copy(count = null, until = it).toJson() } ?: JsonNull
    val gone = overrides.keys - kept.keys
    if (kept.isEmpty() && gone.isNotEmpty()) {
        patch[OVERRIDES] = JsonNull
    } else {
        patch += gone.map { overrideEntry(it, null) }
    }
    if (last == null) patch += overrideEntry(start, JsonObject(mapOf(EXCLUDED to JsonPrimitive(true))))
    return JsonObject(patch)
}

// Whether the object already is as the patch entry would leave it.
private fun JsonObject.holds(
    key: String,
    value: JsonElement,
): Boolean = valueAt(tokensOf(key)) == value.takeUnless { it is JsonNull }
