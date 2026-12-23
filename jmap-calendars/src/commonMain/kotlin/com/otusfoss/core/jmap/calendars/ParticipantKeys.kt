package com.otusfoss.core.jmap.calendars

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Keys for new participants of [event], which may be a series. Its dates name a participant by key
 * alone, so one key means one person on all of them. Someone who has one key already keeps it. Anyone
 * else gets a key made from their address, so two devices that each invite someone never write the
 * same path.
 */
internal class ParticipantKeys(
    event: Map<String, JsonElement>,
) {
    private val named =
        event
            .entriesOnEveryDate("participants")
            .groupBy({ it.first }, { it.second })
            .toMutableMap()

    fun of(address: String): String {
        val kept = named.entries.firstOrNull { (_, entries) -> entries.filterNotNull().nameOnly(address) }?.key
        if (kept != null) return kept
        val bare = address.bareAddress().lowercase()
        val key = free("p_" + bare.replace(NOT_IN_KEY, "_"))
        named[key] = listOf(JsonObject(mapOf("calendarAddress" to JsonPrimitive(bare))))
        return key
    }

    /** [wanted] while no date uses it, else counted on from it, as long as an id may be. */
    fun free(wanted: String): String =
        generateSequence(1) { it + 1 }
            .map { count ->
                val suffix = if (count == 1) "" else "_$count"
                wanted.take(ID_LENGTH - suffix.length) + suffix
            }.first { it !in named }

    private companion object {
        /** The longest id JMAP allows. */
        const val ID_LENGTH = 255
        val NOT_IN_KEY = Regex("[^a-z0-9]")
    }
}

private fun List<JsonObject>.nameOnly(address: String): Boolean =
    isNotEmpty() && all { EventParticipant(it).hasAddress(address) }
