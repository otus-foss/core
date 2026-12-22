package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.calendars.recurrence.OVERRIDES
import com.otusfoss.core.json.types.patchPath
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

/**
 * The `update` PatchObject of `CalendarEvent/set` that turns [before] into [after], with only what
 * differs; empty when nothing does.
 *
 * A changed participant goes property by property, and a changed override by its own key, so what
 * others wrote beside them meanwhile stays. Every other property goes whole, because Stalwart refuses
 * a path below a map, or below an entry of `recurrenceOverrides`, that the event does not have yet.
 */
public fun eventPatch(
    before: CalendarEvent,
    after: CalendarEvent,
): JsonObject {
    val old = before.json
    val new = after.json
    // A server shows the calendar's alerts while they count, so the event's own must be said anew.
    val restated = if (before.useDefaultAlerts && !after.useDefaultAlerts) setOf("alerts") else emptySet()
    return JsonObject(
        (old.keys + new.keys + restated - "id")
            .filter { it in restated || old[it] != new[it] }
            .flatMap { key ->
                val depth = DEPTHS[key]
                if (depth != null) {
                    patchEntries(patchPath(key), old[key], new[key], depth)
                } else {
                    listOf(patchPath(key) to (new[key] ?: JsonNull))
                }
            }.toMap(),
    )
}

/** The paths that differ below [path], going into objects on both sides for [depth] more levels. */
internal fun patchEntries(
    path: String,
    old: JsonElement?,
    new: JsonElement?,
    depth: Int,
): List<Pair<String, JsonElement>> =
    when {
        old == new -> {
            emptyList()
        }

        depth > 0 && old is JsonObject && new is JsonObject -> {
            (old.keys + new.keys).flatMap { patchEntries("$path/${patchPath(it)}", old[it], new[it], depth - 1) }
        }

        else -> {
            listOf(path to (new ?: JsonNull))
        }
    }

/** `recurrenceOverrides` and one override, which goes whole. */
internal const val OVERRIDE_DEPTH = 1

/** `participants`, the participant, and its property. */
internal const val PARTICIPANT_DEPTH = 2

private val DEPTHS = mapOf("participants" to PARTICIPANT_DEPTH, OVERRIDES to OVERRIDE_DEPTH)
