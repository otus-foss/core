package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.json.types.overlappingPatchPath
import com.otusfoss.core.json.types.patchTokens
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

/** The value at [path], or null when there is none. */
internal fun JsonObject.valueAt(path: List<String>): JsonElement? =
    path.fold(this as JsonElement?) { at, name -> (at as? JsonObject)?.get(name) }

/**
 * This object with [patch] applied (RFC 8620, section 5.3), or null when a path does not fit or lies
 * within another, since a PatchObject then has no effect at all.
 */
internal fun JsonObject.patched(patch: Map<String, JsonElement>): JsonObject? =
    patch.entries
        .fold(this as JsonObject?) { target, (key, value) -> target?.with(tokensOf(key), value) }
        // A key that does not read has failed above, so the paths can be compared.
        ?.takeIf { overlappingPatchPath(patch.keys) == null }

private fun JsonObject.with(
    path: List<String>,
    value: JsonElement,
): JsonObject? {
    val name = path.firstOrNull()
    return when {
        name == null -> null
        path.size > 1 -> (this[name] as? JsonObject)?.with(path.drop(1), value)?.let { JsonObject(this + (name to it)) }
        value is JsonNull -> JsonObject(this - name)
        else -> JsonObject(this + (name to value))
    }
}

/**
 * These patches with [changes] written over them, so that no path lies within another: a change
 * drops the entries below its path, and goes inside an entry that holds its path.
 */
internal fun Map<String, JsonElement>.overlaid(changes: Map<String, JsonElement>): Map<String, JsonElement> =
    changes.entries.fold(this) { patches, (key, value) -> patches.overlaid(tokensOf(key), key, value) }

private fun Map<String, JsonElement>.overlaid(
    path: List<String>,
    key: String,
    value: JsonElement,
): Map<String, JsonElement> {
    val rest = filterKeys { !tokensOf(it).startsWith(path) }
    // A key that does not read has no tokens, and it would hold every path.
    val holder =
        rest.keys.firstOrNull { tokensOf(it).isNotEmpty() && path.startsWith(tokensOf(it)) }
            ?: return rest + (key to value)
    val within = path.drop(tokensOf(holder).size)
    val merged = (rest.getValue(holder) as? JsonObject)?.with(within, value)
    return if (merged == null) rest else rest + (holder to merged)
}

/** The reference tokens of a PatchObject key, or none when it does not read, which fits nothing. */
internal fun tokensOf(key: String): List<String> =
    try {
        patchTokens(key)
    } catch (expected: IllegalArgumentException) {
        emptyList()
    }

private fun List<String>.startsWith(prefix: List<String>): Boolean = size >= prefix.size && take(prefix.size) == prefix
