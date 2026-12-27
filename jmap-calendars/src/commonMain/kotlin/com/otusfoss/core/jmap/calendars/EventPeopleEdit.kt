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
    val keys = ParticipantKeys(this)
    // The organizer address of an event says who leads, also before they are one of its participants.
    val leading = event.organizer
    val added =
        wanted
            .filter { (address) -> leading?.isSameAddress(address) != true }
            .filter { (address) -> staying.values.none { it.hasAddress(address) } }
            .associate { (address, name) -> keys.of(address) to invitee(address, name) }
    if (leaving.isEmpty() && added.isEmpty()) return
    val led = staying.values.any { event.isOrganizer(it) || (leading == null && it.isSameAs(organizer)) }
    val address = leading ?: organizer.calendarAddress
    val leader = if (led) emptyMap() else mapOf(keys.of(address) to organizing(address, organizer))
    putOrRemove("participants", staying.mapValues { it.value.json } + leader + added)
}

internal fun MutableMap<String, JsonElement>.answer(
    identities: List<ParticipantIdentity>,
    status: ParticipationStatus,
) {
    val event = CalendarEvent(JsonObject(this))
    val named = event.participants.filterValues { identities.any(it::isSameAs) }.keys
    // Another guest may give the user's address as their email, so that counts only when no calendar address does.
    val mine = named.ifEmpty { setOfNotNull(event.participation(identities)?.key) }
    val isUser = { one: EventParticipant ->
        identities.any(one::isSameAs) || (named.isEmpty() && one.isOneOf(identities))
    }
    // Stalwart tells the organizer about a date only while the date itself says the answer.
    val said = JsonPrimitive(status.value)
    // An override can add the user to its date under a key that is someone else's in the series.
    setAnswers(status, emptyMap(), said) { key, participant -> participant?.let(isUser) ?: (key in mine) }
}

internal fun MutableMap<String, JsonElement>.askAgain() {
    val event = CalendarEvent(JsonObject(this))
    val asked = event.participants.filterValues { !event.isOrganizer(it) }.keys
    val reply = mapOf("expectReply" to JsonPrimitive(true))
    // A date can have guests of its own under any key. A path to an answer alone is the series'.
    setAnswers(ParticipationStatus.NeedsAction, reply, said = null) { key, participant ->
        participant?.let { !event.isOrganizer(it) } ?: (key in asked)
    }
}

/** Picks participants by their [key], or by [participant] where their whole entry is at hand. */
private typealias Chosen = (key: String, participant: EventParticipant?) -> Boolean

/**
 * Gives the [chosen] participants the answer [status], with [extra] for those whose answer changes,
 * and does the same to what they answered for single occurrences, which would still count over it.
 * Where an override has nothing but the answer, [said] takes its place, or nothing when null.
 * An override this empties stays: on a date the rule does not give, it is what makes the occurrence.
 */
private fun MutableMap<String, JsonElement>.setAnswers(
    status: ParticipationStatus,
    extra: Map<String, JsonElement>,
    said: JsonElement?,
    chosen: Chosen,
) {
    val answer = JsonObject(extra + (PARTICIPATION_STATUS to JsonPrimitive(status.value)))
    val participants = child("participants").answered(chosen, answer)
    if (participants.isNotEmpty()) put("participants", JsonObject(participants))
    editOverrides { it.answering(chosen, answer, said) }
}

// An override says an answer by its path, or holds the participant, or all of them.
private fun JsonObject.answering(
    chosen: Chosen,
    answer: JsonObject,
    said: JsonElement?,
): JsonObject =
    JsonObject(
        mapNotNull { (path, value) ->
            val tokens = tokensOf(path)
            val key = tokens.getOrNull(1)
            when {
                tokens.firstOrNull() != "participants" -> path to value
                key == null -> path to value.allAnswered(chosen, answer)
                tokens.size == 2 -> path to if (chosen(key, value.participant)) value.answered(answer) else value
                tokens[2] == PARTICIPATION_STATUS && chosen(key, null) -> said?.let { path to it }
                else -> path to value
            }
        }.toMap(),
    )

private fun JsonElement.allAnswered(
    chosen: Chosen,
    answer: JsonObject,
): JsonElement = (this as? JsonObject)?.let { JsonObject(it.answered(chosen, answer)) } ?: this

private fun Map<String, JsonElement>.answered(
    chosen: Chosen,
    answer: JsonObject,
): Map<String, JsonElement> =
    mapValues { (key, value) -> if (chosen(key, value.participant)) value.answered(answer) else value }

private val JsonElement.participant: EventParticipant?
    get() = (this as? JsonObject)?.let(::EventParticipant)

// Only a changed answer takes the other parts of [answer] too.
private fun JsonElement.answered(answer: JsonObject): JsonElement {
    val participant = this as? JsonObject ?: return this
    val given = EventParticipant(participant).participationStatus
    return if (given != answer.text(PARTICIPATION_STATUS)) JsonObject(participant + answer) else this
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

internal const val PARTICIPATION_STATUS = "participationStatus"
