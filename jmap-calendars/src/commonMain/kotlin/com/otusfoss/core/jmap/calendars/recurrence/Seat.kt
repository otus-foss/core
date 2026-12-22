package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.EventParticipant
import com.otusfoss.core.jmap.calendars.ParticipationStatus
import com.otusfoss.core.jmap.calendars.text
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

/** A participant under one key. A person is an address; without one, as for a room, the key says who. */
internal class Seat(
    val key: String,
    val json: JsonObject,
) {
    private val participant = EventParticipant(json)
    private val addresses = listOfNotNull(participant.calendarAddress, json.text("email"))

    val address: String? get() = addresses.firstOrNull()

    val answered: Boolean get() = participant.participationStatus != ParticipationStatus.NeedsAction.value

    fun isSame(other: Seat): Boolean =
        if (addresses.isEmpty() && other.addresses.isEmpty()) {
            key == other.key
        } else {
            addresses.any(other.participant::hasAddress)
        }

    /** This seat with [changes] to its properties, a null one taking the property away. */
    fun with(changes: Map<String, JsonElement>): Seat =
        Seat(key, JsonObject((json + changes).filterValues { it !is JsonNull }))
}

/** The seats of a `participants` object; none when [participants] is no object. */
internal fun seats(participants: JsonElement?): List<Seat> =
    (participants as? JsonObject)
        .orEmpty()
        .mapNotNull { (key, value) -> (value as? JsonObject)?.let { Seat(key, it) } }

internal fun List<Seat>.toParticipants(): JsonObject = JsonObject(associate { it.key to it.json })
