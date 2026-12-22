package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.calendars.recurrence.tokensOf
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
    // The organizer address of an event says who leads, also before they are one of its participants.
    val leading = event.organizer
    val added =
        wanted
            .filter { (address) -> leading?.isSameAddress(address) != true }
            .filter { (address) -> staying.values.none { it.hasAddress(address) } }
            .associate { (address, name) -> unusedKey("p", taken) to invitee(address, name) }
    if (leaving.isEmpty() && added.isEmpty()) return
    val led = staying.values.any { event.isOrganizer(it) || (leading == null && it.isSameAs(organizer)) }
    val address = leading ?: organizer.calendarAddress
    val leader = if (led) emptyMap() else mapOf(unusedKey("p", taken) to organizing(address, organizer))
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
 * and does the same to what they answered for single occurrences, which would still count over it.
 * An override this empties stays: on a date the rule does not give, it is what makes the occurrence.
 */
private fun MutableMap<String, JsonElement>.setAnswers(
    keys: Set<String>,
    status: ParticipationStatus,
    extra: Map<String, JsonElement>,
) {
    val answer = JsonObject(extra + (STATUS to JsonPrimitive(status.value)))
    val participants = child("participants").answered(keys, answer)
    if (participants.isNotEmpty()) put("participants", JsonObject(participants))
    editOverrides { it.answering(keys, answer) }
}

// An override says an answer by its path, or holds the participant, or all of them.
private fun JsonObject.answering(
    keys: Set<String>,
    answer: JsonObject,
): JsonObject =
    JsonObject(
        mapNotNull { (path, value) ->
            val tokens = tokensOf(path)
            val whose = tokens.getOrNull(1)
            when {
                tokens.firstOrNull() != "participants" -> path to value
                whose == null -> path to value.allAnswered(keys, answer)
                whose !in keys -> path to value
                tokens.size == 2 -> path to value.answered(answer)
                tokens[2] == STATUS -> null
                else -> path to value
            }
        }.toMap(),
    )

private fun JsonElement.allAnswered(
    keys: Set<String>,
    answer: JsonObject,
): JsonElement = (this as? JsonObject)?.let { JsonObject(it.answered(keys, answer)) } ?: this

private fun Map<String, JsonElement>.answered(
    keys: Set<String>,
    answer: JsonObject,
): Map<String, JsonElement> = mapValues { (key, value) -> if (key in keys) value.answered(answer) else value }

// Only a changed answer takes the other parts of [answer] too.
private fun JsonElement.answered(answer: JsonObject): JsonElement {
    val participant = this as? JsonObject
    val changes = participant != null && EventParticipant(participant).participationStatus != answer.text(STATUS)
    return if (changes) JsonObject(participant + answer) else this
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

private fun organizing(
    address: String,
    user: ParticipantIdentity,
): JsonObject =
    buildJsonObject {
        put("@type", "Participant")
        if (user.name.isNotBlank() && address.isSameAddress(user.calendarAddress)) put("name", user.name)
        put("calendarAddress", address)
        putJsonObject("roles") { put("owner", true) }
        put("participationStatus", ParticipationStatus.Accepted.value)
    }

private const val STATUS = "participationStatus"
