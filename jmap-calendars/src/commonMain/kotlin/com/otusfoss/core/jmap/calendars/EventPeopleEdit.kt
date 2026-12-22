package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.json.types.patchPath
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject

/** Makes [people] the invited ones, with [organizer] in charge when nobody is. */
internal fun MutableMap<String, JsonElement>.invite(
    organizer: ParticipantIdentity,
    people: Map<String, String?>,
) {
    val event = CalendarEvent(JsonObject(this))
    val wanted =
        people.entries
            .filterNot { it.key.isSameAddress(organizer.calendarAddress) }
            .distinctBy { it.key.bareAddress().lowercase() }
    val current = event.participants
    // A participant without an address, such as a room, is not one of the people the form lists.
    val leaving =
        current
            .filterValues { participant ->
                participant.email != null &&
                    !event.isOrganizer(participant) &&
                    wanted.none { participant.hasAddress(it.key) }
            }.keys
    val staying = current - leaving
    val taken = current.keys.toMutableSet()
    val added =
        wanted
            .filter { (address) -> staying.values.none { it.hasAddress(address) } }
            .associate { (address, name) -> unusedKey("p", taken) to invitee(address, name) }
    if (leaving.isEmpty() && added.isEmpty()) return
    val led = staying.values.any { event.isOrganizer(it) || it.isSameAs(organizer) }
    val leader = if (led) emptyMap() else mapOf(unusedKey("p", taken) to organizing(organizer))
    putOrRemove("participants", staying.mapValues { it.value.json } + leader + added)
}

internal fun MutableMap<String, JsonElement>.answer(
    identities: List<ParticipantIdentity>,
    status: ParticipationStatus,
) {
    val mine = CalendarEvent(JsonObject(this)).participation(identities) ?: return
    setAnswers(setOf(mine.key), status, emptyMap())
}

internal fun MutableMap<String, JsonElement>.askAgain() {
    val event = CalendarEvent(JsonObject(this))
    val asked = event.participants.filterValues { !event.isOrganizer(it) }.keys
    setAnswers(asked, ParticipationStatus.NeedsAction, mapOf("expectReply" to JsonPrimitive(true)))
}

/**
 * Gives the participants [keys] the answer [status], with [extra] for those whose answer changes,
 * and drops the answers they gave for single occurrences, which would still count over it. An
 * override this empties stays: on a date the rule does not give, it is what makes the occurrence.
 */
private fun MutableMap<String, JsonElement>.setAnswers(
    keys: Set<String>,
    status: ParticipationStatus,
    extra: Map<String, JsonElement>,
) {
    val answer = extra + ("participationStatus" to JsonPrimitive(status.value))
    val participants =
        child("participants").mapValues { (key, value) ->
            val participant = value as? JsonObject
            val changes =
                key in keys && participant != null &&
                    EventParticipant(participant).participationStatus != status.value
            if (changes) JsonObject(participant + answer) else value
        }
    if (participants.isNotEmpty()) put("participants", JsonObject(participants))
    val own = keys.map { patchPath("participants", it, "participationStatus") }.toSet()
    val overrides = child("recurrenceOverrides")
    val cleared = overrides.mapValues { (_, patch) -> (patch as? JsonObject)?.let { JsonObject(it - own) } ?: patch }
    if (cleared != overrides) put("recurrenceOverrides", JsonObject(cleared))
}

private fun invitee(
    address: String,
    name: String?,
): JsonObject =
    buildJsonObject {
        put("@type", "Participant")
        if (!name.isNullOrBlank()) put("name", name)
        put("calendarAddress", MAILTO + address.bareAddress())
        put("participationStatus", ParticipationStatus.NeedsAction.value)
        put("expectReply", true)
    }

private fun organizing(identity: ParticipantIdentity): JsonObject =
    buildJsonObject {
        put("@type", "Participant")
        if (identity.name.isNotBlank()) put("name", identity.name)
        put("calendarAddress", identity.calendarAddress)
        putJsonObject("roles") { put("owner", true) }
        put("participationStatus", ParticipationStatus.Accepted.value)
    }
