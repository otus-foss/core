package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.json.types.patchPath
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

/** This whole list of a date with [seat] in it once, keeping the answer they gave there. */
internal fun List<Seat>.having(seat: Seat): List<Seat> {
    val mine = filter(seat::isSame)
    if (mine.isEmpty()) return this + Seat(freeKey(seat.key, map { it.key }.toSet()), seat.json)
    val one = mine.preferred()
    return filter { it === one || !seat.isSame(it) }
}

/** This override by paths, so that its date has [seat] once, over the series' people [after] the change. */
internal fun Map<String, JsonElement>.having(
    seat: Seat,
    after: List<Seat>,
): Map<String, JsonElement> {
    val path = patchPath(PARTICIPANTS, seat.key)
    val open = if (get(path) == JsonNull) this - path else this
    val own = open.entries().filter(seat::isSame)
    return if (own.isEmpty()) open.joinedBy(seat, after) else open.moved(own.preferred(), own, seat.key, after)
}

/** The participants a date gives by their paths, `participants/<key>`. */
internal fun Map<String, JsonElement>.entries(): List<Seat> = mapNotNull { (path, value) -> entryAt(path, value) }

private fun entryAt(
    path: String,
    value: JsonElement,
): Seat? {
    val tokens = tokensOf(path)
    val entry = tokens.size == 2 && tokens[0] == PARTICIPANTS
    return (value as? JsonObject)?.takeIf { entry }?.let { Seat(tokens[1], it) }
}

private fun List<Seat>.preferred(): Seat = firstOrNull { it.answered } ?: first()

// The date inherits them from the series, unless it has someone else under their key.
private fun Map<String, JsonElement>.joinedBy(
    seat: Seat,
    after: List<Seat>,
): Map<String, JsonElement> {
    val there = (after + entries()).associateBy { it.key }
    if (there.values.any(seat::isSame)) return this
    return this + (patchPath(PARTICIPANTS, freeKey(seat.key, there.keys)) to seat.json)
}

// The date's own entry of them moves to the series' key, so it lists them once.
private fun Map<String, JsonElement>.moved(
    one: Seat,
    own: List<Seat>,
    seriesKey: String,
    after: List<Seat>,
): Map<String, JsonElement> {
    val taken = entries().any { it.key == seriesKey && !it.isSame(one) }
    val key = if (taken) one.key else seriesKey
    val cleared =
        own.map { it.key }.filter { it != key }.fold(this) { patch, old ->
            val path = patchPath(PARTICIPANTS, old)
            if (after.any { it.key == old }) patch + (path to JsonNull) else patch - path
        }
    return cleared + (patchPath(PARTICIPANTS, key) to one.json)
}

private fun freeKey(
    wanted: String,
    taken: Set<String>,
): String = generateSequence(1) { it + 1 }.map { if (it == 1) wanted else "${wanted}_$it" }.first { it !in taken }
