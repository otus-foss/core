package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.EventParticipant
import com.otusfoss.core.jmap.calendars.ParticipantKeys
import com.otusfoss.core.jmap.calendars.child
import com.otusfoss.core.json.types.patchPath
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * These changes, written for the occurrence at [id], with each participant they add under a key that
 * holds on every date. One occurrence does not show the keys of the other dates, so the key picked on
 * it can be another person's there.
 */
internal fun Map<String, JsonElement>.keyedForEveryDate(
    series: Series,
    id: LocalDateTime,
): Map<String, JsonElement> {
    val keys = ParticipantKeys(series.event.json)
    val there = series.occurrence(id).child(PARTICIPANTS).keys
    val keyOf = { key: String, value: JsonElement ->
        val added = (value as? JsonObject)?.takeUnless { key in there }
        added?.let { EventParticipant(it).calendarAddress }?.let(keys::of) ?: key
    }
    return entries.associate { (path, value) ->
        val tokens = tokensOf(path)
        when {
            tokens.firstOrNull() != PARTICIPANTS -> path to value
            tokens.size == 2 -> patchPath(PARTICIPANTS, keyOf(tokens[1], value)) to value
            tokens.size == 1 && value is JsonObject -> path to JsonObject(value.mapKeys { keyOf(it.key, it.value) })
            else -> path to value
        }
    }
}

/**
 * These changes with a whole list of participants said person by person, as it is for the first
 * people of an event. A date that has people of its own then gains them and keeps its own.
 */
internal fun Map<String, JsonElement>.personByPerson(): Map<String, JsonElement> {
    val people = get(PARTICIPANTS) as? JsonObject ?: return this
    return this - PARTICIPANTS + people.mapKeys { patchPath(PARTICIPANTS, it.key) }
}

private const val PARTICIPANTS = "participants"
