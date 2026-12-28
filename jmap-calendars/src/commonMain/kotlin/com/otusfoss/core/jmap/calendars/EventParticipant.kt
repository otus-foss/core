package com.otusfoss.core.jmap.calendars

import kotlinx.serialization.json.JsonObject

/** Someone taking part in a [CalendarEvent]. */
public data class EventParticipant(
    public val json: JsonObject,
) {
    public val name: String? get() = json.text("name")?.ifBlank { null }
    public val calendarAddress: String? get() = json.text("calendarAddress")

    /** Their email address: `email`, else the one in a `mailto:` [calendarAddress]. */
    public val email: String?
        get() = json.text("email") ?: mailbox

    private val mailbox: String?
        get() = calendarAddress?.takeIf { it.startsWith(MAILTO, ignoreCase = true) }?.bareAddress()

    public val roles: Set<String> get() = json.child("roles").keys

    /** `needs-action`, `accepted`, `declined`, `tentative`, or `delegated`. */
    public val participationStatus: String
        get() = json.text("participationStatus") ?: ParticipationStatus.NeedsAction.value

    /** Whether this is [identity], by calendar address, without regard to case or `mailto:`. */
    public fun isSameAs(identity: ParticipantIdentity): Boolean =
        calendarAddress?.isSameAddress(identity.calendarAddress) == true

    /** Whether [address], with or without `mailto:`, is their calendar address or email. */
    public fun hasAddress(address: String): Boolean =
        listOfNotNull(calendarAddress, json.text("email")).any { it.isSameAddress(address) }
}

/** An answer to an invitation, as `participationStatus` [value] writes it. */
public enum class ParticipationStatus(
    public val value: String,
) {
    NeedsAction("needs-action"),
    Accepted("accepted"),
    Tentative("tentative"),
    Declined("declined"),
}

/**
 * The user among the participants, by the key that names them in a patch; null when they take no part.
 * Their calendar address names them, or their email when nobody has their calendar address.
 */
public fun CalendarEvent.participation(identities: List<ParticipantIdentity>): Map.Entry<String, EventParticipant>? =
    participants.entries.firstOrNull { (_, participant) -> identities.any(participant::isSameAs) }
        ?: participants.entries.firstOrNull { (_, participant) -> participant.isOneOf(identities) }

internal fun EventParticipant.isOneOf(identities: List<ParticipantIdentity>): Boolean =
    identities.any { hasAddress(it.calendarAddress) }

/** Whether [participant] organizes this event, so nobody waits for their answer. */
public fun CalendarEvent.isOrganizer(participant: EventParticipant): Boolean =
    "owner" in participant.roles ||
        organizer?.let { participant.calendarAddress?.isSameAddress(it) } == true

/** This calendar address without its `mailto:`. */
public fun String.bareAddress(): String = if (startsWith(MAILTO, ignoreCase = true)) drop(MAILTO.length) else this

internal fun String.isSameAddress(other: String): Boolean =
    bareAddress().isNotEmpty() && bareAddress().equals(other.bareAddress(), ignoreCase = true)

internal const val MAILTO = "mailto:"
