package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.patchEntries
import com.otusfoss.core.json.types.patchPath
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

/**
 * The entries of a patch that turn the overrides [old] into [new]. An override that the event has
 * gets only what differs, so an answer that someone gave for that date meanwhile stays.
 */
internal fun overrideEntries(
    old: JsonElement?,
    new: JsonElement?,
): List<Pair<String, JsonElement>> {
    if (old !is JsonObject || new !is JsonObject) return patchEntries(OVERRIDES, old, new, depth = 0)
    return (old.keys + new.keys).flatMap { key ->
        val depth = if (leadsByPath(old[key], new[key])) 1 else 0
        patchEntries(patchPath(OVERRIDES, key), old[key], new[key], depth)
    }
}

/**
 * Whether the paths that differ turn the override [old] into [new] on the server too. A null at a
 * path takes the key away, so it cannot say that one date has no such thing. Stalwart drops an empty
 * override, and it splits a map that an override holds whole, so paths into those may miss. A date
 * that is deleted keeps nothing.
 */
private fun leadsByPath(
    old: JsonElement?,
    new: JsonElement?,
): Boolean {
    if (old !is JsonObject || new !is JsonObject || old.isEmpty()) return false
    val changed = (old.keys + new.keys).filter { old[it] != new[it] }
    return changed.none {
        it == EXCLUDED || new[it] is JsonNull || (old[it] is JsonObject && tokensOf(it).size == 1)
    }
}
