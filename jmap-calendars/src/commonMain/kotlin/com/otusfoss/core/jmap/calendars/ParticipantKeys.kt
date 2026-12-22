package com.otusfoss.core.jmap.calendars

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * Keys for new participants of [event], which may be a series. Its dates name a participant by key
 * alone, so one key means one person on all of them: someone a date already has keeps their key, and
 * nobody gets a key that a date uses for someone else.
 */
internal class ParticipantKeys(
    event: Map<String, JsonElement>,
) {
    private val named = event.entriesOnEveryDate("participants").groupBy({ it.first }, { it.second })
    private val taken = event.takenKeys("participants")

    fun of(address: String): String =
        named.entries
            .firstOrNull { (_, entries) -> entries.filterNotNull().nameOnly(address) }
            ?.key ?: unusedKey("p", taken)
}

private fun List<JsonObject>.nameOnly(address: String): Boolean =
    isNotEmpty() && all { EventParticipant(it).hasAddress(address) }
