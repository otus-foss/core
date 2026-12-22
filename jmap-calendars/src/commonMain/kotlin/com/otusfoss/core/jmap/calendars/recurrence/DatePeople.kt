package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.json.types.patchPath
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

/**
 * What one date says about people, after [change] to a series that had [before] and has [after] now.
 * On the [edited] date the change also reaches the date's own guests.
 */
internal class DatePeople(
    private val change: PeopleChange,
    private val before: List<Seat>,
    private val after: List<Seat>,
    private val edited: Boolean,
) {
    // The series' seats of those who were added, which every date has afterwards.
    private val joining = after.filter { seat -> change.added.any(seat::isSame) }

    fun on(override: JsonObject): JsonObject = if (PARTICIPANTS in override) wholeList(override) else byPath(override)

    private fun wholeList(override: JsonObject): JsonObject {
        val there = seats(override[PARTICIPANTS])
        val kept = there.filterNot(change::removes).map(::altered)
        val people = joining.fold(kept) { list, seat -> list.having(seat) }.toParticipants()
        if (people == there.toParticipants()) return override
        return JsonObject(override + (PARTICIPANTS to people))
    }

    private fun byPath(override: JsonObject): JsonObject {
        val kept = override.mapNotNull { (path, value) -> said(path, value) }.toMap()
        val patch = joining.fold(kept) { patch, seat -> patch.having(seat, after) }
        // Nothing fits below `participants` once the series has none, so the date holds its people whole.
        return JsonObject(if (after.isEmpty() && before.isNotEmpty()) patch.asWholeList() else patch)
    }

    // What the date still says under one path; null when it says it no more.
    private fun said(
        path: String,
        value: JsonElement,
    ): Pair<String, JsonElement>? {
        val tokens = tokensOf(path)
        val key = tokens.getOrNull(1)
        return when {
            tokens.firstOrNull() != PARTICIPANTS || key == null -> path to value
            tokens.size > 2 -> (path to value).takeIf { stands(key, tokens[2]) }
            value is JsonObject -> entry(path, Seat(key, value))
            else -> (path to value).takeIf { after.any { it.key == key } }
        }
    }

    // A path below a series entry stands while that entry does and the change says nothing about it.
    private fun stands(
        key: String,
        property: String,
    ): Boolean {
        val seat = before.firstOrNull { it.key == key } ?: return true
        return !change.removes(seat) && property !in change.of(seat)
    }

    // A date that put someone else in place of the series' person stays without that person.
    private fun entry(
        path: String,
        seat: Seat,
    ): Pair<String, JsonElement>? =
        when {
            !change.removes(seat) -> path to altered(seat).json
            after.any { it.key == seat.key } -> path to JsonNull
            else -> null
        }

    private fun altered(seat: Seat): Seat = if (edited || before.any(seat::isSame)) seat.with(change.of(seat)) else seat

    private fun Map<String, JsonElement>.asWholeList(): Map<String, JsonElement> {
        val own = entries()
        val rest = filterKeys { tokensOf(it).firstOrNull() != PARTICIPANTS }
        return if (own.isEmpty()) rest else rest + (PARTICIPANTS to own.toParticipants())
    }
}
