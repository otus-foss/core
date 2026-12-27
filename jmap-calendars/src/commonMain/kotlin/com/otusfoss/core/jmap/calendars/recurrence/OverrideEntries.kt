package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.patchEntries
import com.otusfoss.core.json.types.patchPath
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

/**
 * The entries of a patch that turn the overrides [old] into [new]. An override that the event has
 * gets only what differs, so an answer that someone gave for that date meanwhile stays. When all of
 * [old] is empty, [new] goes whole: Stalwart drops the property with the last override that says
 * something, and refuses a path into it from then on. Without any override before and after there is
 * no entry, since a null would delete those that others wrote meanwhile.
 */
internal fun overrideEntries(
    old: JsonElement?,
    new: JsonElement?,
): List<Pair<String, JsonElement>> {
    val stored = (old as? JsonObject).orEmpty()
    if (new !is JsonObject || stored.values.all(::isEmpty)) {
        val kept = old.takeUnless { stored.isEmpty() }
        return patchEntries(OVERRIDES, kept, new.takeUnless { it == null || isEmpty(it) }, depth = 0)
    }
    return (stored.keys + new.keys).flatMap { key ->
        val depth = if (leadsByPath(stored[key], new[key])) 1 else 0
        patchEntries(patchPath(OVERRIDES, key), stored[key], new[key], depth)
    }
}

/**
 * Whether the paths that differ turn the override [old] into [new] on the server too. A null at a
 * path takes the key away, so it cannot say that one date has no such thing. Stalwart drops an empty
 * override, and it stores an object in one by the parts that differ from the series, which a path to
 * the object may leave behind. A date that is deleted keeps nothing.
 */
private fun leadsByPath(
    old: JsonElement?,
    new: JsonElement?,
): Boolean {
    if (old !is JsonObject || new !is JsonObject || old.isEmpty()) return false
    val changed = (old.keys + new.keys).filter { old[it] != new[it] }
    return changed.none { it == EXCLUDED || new[it] is JsonNull || old[it] is JsonObject }
}

private fun isEmpty(override: JsonElement): Boolean = override is JsonObject && override.isEmpty()
