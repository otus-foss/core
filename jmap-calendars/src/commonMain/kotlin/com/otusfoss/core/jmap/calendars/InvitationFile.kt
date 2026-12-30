package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.json.types.patchPath
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * The event of a calendar file next to what the user's calendars hold: the event [parsed] from it,
 * the copy [stored] on the server, if any, and the [identities] the user takes part as.
 */
public class InvitationFile(
    public val parsed: CalendarEvent,
    public val stored: CalendarEvent?,
    public val identities: List<ParticipantIdentity>,
) {
    /** Whether the file is newer than the stored event. */
    public val brings: Boolean = stored != null && parsed.isNewerThan(stored)

    /** The event as it stands now: an older file never takes a newer event back. */
    public val current: CalendarEvent = if (stored == null || brings) parsed else stored

    /** A cancellation counts unless the event changed after it was sent. */
    public val cancelled: Boolean =
        current.isCancelled ||
            (parsed.isCancellation && (stored == null || parsed.sequence >= stored.sequence))

    private val me = current.participation(identities)

    /**
     * The user's participation in the current event. A newer file of the same sequence changes
     * nothing they answered to, so it keeps the stored answer.
     */
    public val participation: String? =
        (stored?.takeIf { it.sequence == current.sequence }?.participation(identities) ?: me)
            ?.value
            ?.participationStatus

    /** Whether the user is asked to answer, and not only handed an event to keep. */
    public val asksForAnswer: Boolean = me != null && !parsed.isPublished

    /** Whether the user sent this themselves, so there is nothing to answer. */
    public val ownEvent: Boolean =
        !parsed.isPublished &&
            identities.any { it.calendarAddress.isSameAddress(parsed.organizer.orEmpty()) }

    /**
     * What puts the event into the calendar [calendarId] with the user's [answer], or none for null:
     * the object to create when nothing is stored, else a patch of the stored event with what the file
     * changed. The patch is empty when there is nothing to change, as when the user is no longer
     * invited. Send it with [SendSchedulingMessages] so the organizer hears the answer.
     */
    public fun saving(
        calendarId: String,
        answer: ParticipationStatus?,
    ): JsonObject {
        val target = "calendarIds" to JsonObject(mapOf(calendarId to JsonPrimitive(true)))
        val answered = if (answer == null) parsed else parsed.edited { answer(identities, answer) }
        if (stored == null) return JsonObject(answered.storableProperties + target)
        val patch = if (brings) answered.changing(stored) else answerPatch(answer)
        return JsonObject(if (calendarId in stored.calendarIds) patch else patch + target)
    }

    /** Only the user's own status, so nobody else's answer is touched. */
    private fun answerPatch(answer: ParticipationStatus?): Map<String, JsonElement> {
        if (me == null || answer == null) return emptyMap()
        return mapOf("participants/${patchPath(me.key)}/$PARTICIPATION_STATUS" to JsonPrimitive(answer.value))
    }
}

/** What this file changes in the [stored] event, leaving the user's own settings, such as alerts, alone. */
private fun CalendarEvent.changing(stored: CalendarEvent): Map<String, JsonElement> {
    val changed = (storableProperties - USERS_OWN).filter { (name, value) -> stored.json[name] != value }
    val removed = CLEARABLE.filter { it in stored.json && it !in json }
    return changed + removed.associateWith { JsonNull }
}

/** What names a stored event, or is the user's to choose, so a new version from the organizer keeps it. */
private val USERS_OWN =
    setOf(
        "@type",
        "uid",
        "created",
        "recurrenceId",
        "recurrenceIdTimeZone",
        "alerts",
        "useDefaultAlerts",
        "color",
        "keywords",
        "categories",
        "freeBusyStatus",
        "privacy",
    )

/** What an organizer can take away again, such as a place. */
private val CLEARABLE =
    setOf(
        "description",
        "locations",
        "virtualLocations",
        "links",
        "recurrenceRule",
        "recurrenceOverrides",
        "showWithoutTime",
        "status",
    )
