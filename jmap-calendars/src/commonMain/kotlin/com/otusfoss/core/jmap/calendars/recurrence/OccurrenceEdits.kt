package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.flag
import com.otusfoss.core.jmap.calendars.text
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.time.Duration.Companion.seconds

/**
 * The `/set` patch that applies [changes] to the occurrence at [recurrenceId] alone. [changes] is a
 * PatchObject written for that occurrence, such as `{"title": "Retro"}` or a new `start`. A value
 * that is the series' own again leaves the override, so later changes of the series reach it. Empty
 * when nothing changes. Changes that leave the default alerts keep their `alerts`.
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
    val merged = (written - EXCLUDED).overlaid(changes)
    // While the series uses the default alerts, its `alerts` are the calendar's. An occurrence that
    // leaves the defaults says its own, also when they read the same.
    val leaves = merged["useDefaultAlerts"] == JsonPrimitive(false) && instance.flag("useDefaultAlerts") == true
    val override =
        merged.filterNot { (key, value) ->
            key in changes && !(leaves && key == "alerts") && instance.holds(key, value)
        }
    require(instance.patched(override) != null) { "a path of the changes does not fit the occurrence" }
    if (override == written) return JsonObject(emptyMap())
    return JsonObject(mapOf(series.overrideEntry(recurrenceId, JsonObject(override))))
}

/**
 * The `/set` patch that removes the occurrence at [recurrenceId]. An occurrence the rule gives is
 * marked as excluded and still counts toward the rule's `count`. One that an override added is
 * taken out.
 *
 * Throws [IllegalArgumentException] when the series has no occurrence at [recurrenceId].
 */
public fun CalendarEvent.excludedOccurrence(recurrenceId: LocalDateTime): JsonObject {
    val series = series()
    require(series.has(recurrenceId)) { "no occurrence at $recurrenceId" }
    val excluded = JsonObject(mapOf(EXCLUDED to JsonPrimitive(true)))
    val override = excluded.takeUnless { series.isAdded(recurrenceId) }
    return JsonObject(mapOf(series.overrideEntry(recurrenceId, override)))
}

/**
 * The `/set` patch that ends the series before the occurrence at [recurrenceId]: the rule ends with
 * the last occurrence before it, in place of any `count`, and later overrides go. Null when nothing
 * would be left, so the event is destroyed instead.
 *
 * A rule this module does not expand keeps its parts and ends one second before the split, or
 * earlier if it already did. It may give more than is listed here, so a split after the start always
 * leaves something.
 *
 * Throws [IllegalArgumentException] when the series has no occurrence at [recurrenceId], and when a
 * rule this module does not expand has a `count`, since what is left of it cannot be counted. The
 * series can then only be changed as a whole or one occurrence at a time.
 */
public fun CalendarEvent.endedBefore(recurrenceId: LocalDateTime): JsonObject? {
    val series = series()
    require(series.has(recurrenceId)) { "no occurrence at $recurrenceId" }
    val ruled = series.expansion.before(recurrenceId).toList()
    val kept = series.overrides.filterKeys { it < recurrenceId }
    val unlisted = series.ruleJson != null && !series.expansion.expands && recurrenceId > series.start
    val shows = unlisted || kept.values.any { !it.excluded } || ruled.any { it !in series.overrides }
    return if (shows) series.endPatch(recurrenceId, ruled.lastOrNull(), kept) else null
}

/**
 * Ends the rule before [split] and keeps the overrides in [kept]. Without a [last] occurrence of the
 * rule before the split, only added dates are left, and the series' start is excluded.
 */
private fun Series.endPatch(
    split: LocalDateTime,
    last: LocalDateTime?,
    kept: Map<LocalDateTime, Override>,
): JsonObject {
    val patch = linkedMapOf<String, JsonElement>()
    endedRule(split, last)?.let { patch[RULE] = it }
    // By their keys, so that what others wrote for earlier dates meanwhile stays.
    patch += (overrides.keys - kept.keys).map { overrideEntry(it, null) }
    if (last == null) patch += overrideEntry(start, JsonObject(mapOf(EXCLUDED to JsonPrimitive(true))))
    return JsonObject(patch)
}

private fun Series.endedRule(
    split: LocalDateTime,
    last: LocalDateTime?,
): JsonElement? {
    val written = ruleJson ?: return null
    val expanded = rule?.takeIf { expansion.expands }
    return when {
        last == null -> JsonNull
        expanded != null -> expanded.copy(count = null, until = last).toJson()
        else -> written.endingBefore(split)
    }
}

// A rule that does not expand cannot say its last date before the split, so it ends just before it.
private fun JsonObject.endingBefore(split: LocalDateTime): JsonObject {
    require("count" !in this) { "what is left of the count of a rule that does not expand is unknown" }
    val before = split.toInstant(TimeZone.UTC).minus(1.seconds).toLocalDateTime(TimeZone.UTC)
    val until = text("until")?.toLocalDateTimeOrNull()?.takeIf { it < before } ?: before
    return JsonObject(this + ("until" to JsonPrimitive(until.toJsonText())))
}

// Whether the object already is as the patch entry would leave it.
private fun JsonObject.holds(
    key: String,
    value: JsonElement,
): Boolean = valueAt(tokensOf(key)) == value.takeUnless { it is JsonNull }
