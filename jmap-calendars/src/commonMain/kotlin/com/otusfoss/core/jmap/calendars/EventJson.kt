package com.otusfoss.core.jmap.calendars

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

/** Puts the object with [entries] at [name], or removes [name] when there are none. */
internal fun MutableMap<String, JsonElement>.putOrRemove(
    name: String,
    entries: Map<String, JsonElement>,
) {
    if (entries.isEmpty()) remove(name) else put(name, JsonObject(entries))
}

/** A new map key such as `p2`, added to [taken]. */
internal fun unusedKey(
    prefix: String,
    taken: MutableSet<String>,
): String = generateSequence(1) { it + 1 }.map { "$prefix$it" }.first { taken.add(it) }
