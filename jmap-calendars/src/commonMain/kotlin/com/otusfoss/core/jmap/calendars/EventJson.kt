package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.calendars.recurrence.OVERRIDES
import com.otusfoss.core.jmap.calendars.recurrence.tokensOf
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

internal fun JsonObject.text(name: String): String? =
    (this[name] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull

internal fun JsonObject.flag(name: String): Boolean? = (this[name] as? JsonPrimitive)?.booleanOrNull

/** The entries of the object at [name]; none when there is no object. */
internal fun Map<String, JsonElement>.child(name: String): Map<String, JsonElement> =
    (this[name] as? JsonObject).orEmpty()

/** The entries of [child] that are objects themselves. */
internal fun Map<String, JsonElement>.objects(name: String): Map<String, JsonObject> =
    child(name).mapNotNull { (key, value) -> (value as? JsonObject)?.let { key to it } }.toMap()

/**
 * Puts the object with [entries] at [name], or removes [name] when there are none. What single
 * occurrences say about an entry that is gone goes with it, since a path that no longer fits would
 * leave their whole override without effect.
 */
internal fun MutableMap<String, JsonElement>.putOrRemove(
    name: String,
    entries: Map<String, JsonElement>,
) {
    val gone = child(name).keys - entries.keys
    if (entries.isEmpty()) remove(name) else put(name, JsonObject(entries))
    editOverrides { override ->
        JsonObject(
            override.filterKeys { path ->
                val tokens = tokensOf(path)
                tokens.size < 2 || tokens[0] != name || (entries.isNotEmpty() && tokens[1] !in gone)
            },
        )
    }
}

/** Puts every override of a series through [edit], and writes them back when one differs. */
internal fun MutableMap<String, JsonElement>.editOverrides(edit: (JsonObject) -> JsonObject) {
    val overrides = child(OVERRIDES)
    val edited = overrides.mapValues { (_, override) -> (override as? JsonObject)?.let(edit) ?: override }
    if (edited != overrides) put(OVERRIDES, JsonObject(edited))
}

/**
 * What the event and each date of it have at [name], by key. A date's override names an entry by a
 * path, such as `participants/p1`, or holds the whole object. The entry is null where the override
 * takes it away or says only a part of it.
 */
internal fun Map<String, JsonElement>.entriesOnEveryDate(name: String): List<Pair<String, JsonObject?>> {
    val dates = child(OVERRIDES).values.filterIsInstance<JsonObject>()
    return objects(name).toList() + dates.flatMap { it.entriesAt(name) }
}

private fun JsonObject.entriesAt(name: String): List<Pair<String, JsonObject?>> =
    flatMap { (path, value) ->
        val tokens = tokensOf(path)
        when {
            tokens.firstOrNull() != name -> emptyList()
            tokens.size == 1 -> (value as? JsonObject).orEmpty().map { (key, entry) -> key to entry as? JsonObject }
            else -> listOf(tokens[1] to (value as? JsonObject).takeIf { tokens.size == 2 })
        }
    }

/** The keys a new entry at [name] must leave alone: under one it would be one with a date's own. */
internal fun Map<String, JsonElement>.takenKeys(name: String): MutableSet<String> =
    (child(name).keys + entriesOnEveryDate(name).map { it.first }).toMutableSet()

/** A new map key such as `p2`, added to [taken]. */
internal fun unusedKey(
    prefix: String,
    taken: MutableSet<String>,
): String = generateSequence(1) { it + 1 }.map { "$prefix$it" }.first { taken.add(it) }
