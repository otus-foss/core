package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.PARTICIPANT_DEPTH
import com.otusfoss.core.jmap.calendars.patchEntries
import com.otusfoss.core.json.types.patchPath
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/**
 * The `/set` patch that applies [changes] to every occurrence. [changes] is a PatchObject written for
 * the occurrence at [recurrenceId], so a new `start` moves the series by as many days as it moves
 * that occurrence, to its new time of day. Overrides lose what [changes] sets and keep the rest.
 * `{"recurrenceRule": null}` ends the repeating and leaves one event at the series' start.
 * People go by address: who the changes take off leaves every date, who they add joins every date,
 * and what they alter about someone the series has holds everywhere. A date keeps its own guests.
 */
public fun CalendarEvent.patchedSeries(
    recurrenceId: LocalDateTime,
    changes: JsonObject,
): JsonObject {
    val series = series()
    require(series.has(recurrenceId)) { "no occurrence at $recurrenceId" }
    val shown = series.startOf(recurrenceId)
    return series.rewritten(recurrenceId, changes, shown = shown, movedFrom = shown, wholeSeries = true)
}

/**
 * Splits the series so that [changes], written for the occurrence at [recurrenceId], apply to it and
 * every later one. The old series ends before it. The new event has [uid], starts at the changed
 * `start`, takes the later overrides along, and keeps what is left of a `count`. Each names the
 * other in `relatedTo`.
 *
 * Throws [IllegalArgumentException] when the series has no occurrence at [recurrenceId], and when a
 * rule this module does not expand has a `count`; see [endedBefore].
 */
public fun CalendarEvent.splitAt(
    recurrenceId: LocalDateTime,
    changes: JsonObject,
    uid: String,
): SeriesSplit {
    val series = series()
    val ending = endedBefore(recurrenceId) ?: return SeriesSplit(series.fromFirst(recurrenceId, changes), null)
    val rest =
        if (changes[RULE] is JsonNull) {
            series.alone(
                recurrenceId,
                changes,
            )
        } else {
            series.rest(recurrenceId, changes)
        }
    return SeriesSplit(
        patch = JsonObject(ending + series.relateNext(uid)),
        following = CalendarEvent(JsonObject(rest - SERVER_SET + ("uid" to JsonPrimitive(uid)) + series.relateFirst())),
    )
}

// This and the later occurrences as their own series, with the changes on all of them.
private fun Series.rest(
    recurrenceId: LocalDateTime,
    changes: JsonObject,
): JsonObject {
    val newRule = changes[RULE] != null
    val later = if (newRule) withOverridesFrom(recurrenceId) else restartedAt(recurrenceId)
    val shown = startOf(recurrenceId)
    val movedFrom = if (newRule) shown else recurrenceId
    val patch = later.rewritten(recurrenceId, changes, shown, movedFrom, wholeSeries = false)
    return requireNotNull(later.event.json.patched(patch)) { "the changes do not fit" }
}

// Nothing comes before the occurrence, so the event itself changes. A new rule still starts where it does.
private fun Series.fromFirst(
    recurrenceId: LocalDateTime,
    changes: JsonObject,
): JsonObject {
    if (changes[RULE] is JsonNull) return reducedTo(recurrenceId, changes)
    val shown = startOf(recurrenceId)
    val wholeSeries = changes[RULE] !is JsonObject
    return rewritten(recurrenceId, changes, shown, movedFrom = shown, wholeSeries)
}

private fun Series.reducedTo(
    recurrenceId: LocalDateTime,
    changes: JsonObject,
): JsonObject {
    val only = alone(recurrenceId, changes) - RECURRENCE_ID
    val differing =
        (event.json.keys + only.keys - PARTICIPANTS - OVERRIDES)
            .filter { event.json[it] != only[it] }
            .associateWith { only[it] ?: JsonNull }
    val people = patchEntries(PARTICIPANTS, event.json[PARTICIPANTS], only[PARTICIPANTS], PARTICIPANT_DEPTH)
    return JsonObject(differing + people + overrideEntries(event.json[OVERRIDES], null))
}

// Without a rule, only the occurrence itself goes on, as it looks now.
private fun Series.alone(
    recurrenceId: LocalDateTime,
    changes: JsonObject,
): JsonObject = requireNotNull(occurrence(recurrenceId).patched(changes - RULE)) { "the changes do not fit" }

private fun Series.relateNext(uid: String): Map<String, JsonElement> =
    if (event.json["relatedTo"] is JsonObject) {
        mapOf(patchPath("relatedTo", uid) to relation("next"))
    } else {
        mapOf("relatedTo" to JsonObject(mapOf(uid to relation("next"))))
    }

// A later part of a series names the very first one, not the part it was split from.
private fun Series.relateFirst(): Map<String, JsonElement> {
    val earlier = (event.json["relatedTo"] as? JsonObject).orEmpty().entries
    val first =
        earlier
            .firstOrNull { (_, value) -> (value as? JsonObject)?.valueAt(listOf("relation", "first")) != null }
            ?.key ?: event.uid ?: return emptyMap()
    return mapOf("relatedTo" to JsonObject(mapOf(first to relation("first"))))
}

private fun relation(kind: String): JsonObject =
    buildJsonObject {
        put("@type", "Relation")
        putJsonObject("relation") { put(kind, true) }
    }

// What belongs to the stored event and not to a copy of it.
private val SERVER_SET =
    setOf(
        "baseEventId",
        "created",
        "id",
        "isOrigin",
        "method",
        RECURRENCE_ID,
        "recurrenceIdTimeZone",
        "relatedTo",
        "sequence",
        "uid",
        "updated",
        "utcEnd",
        "utcStart",
    )
