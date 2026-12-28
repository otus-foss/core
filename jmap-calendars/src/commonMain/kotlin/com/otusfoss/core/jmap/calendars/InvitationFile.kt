package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.calendars.recurrence.OVERRIDES
import com.otusfoss.core.jmap.calendars.recurrence.Override
import com.otusfoss.core.jmap.calendars.recurrence.Series
import com.otusfoss.core.jmap.calendars.recurrence.isRecurring
import com.otusfoss.core.jmap.calendars.recurrence.tokensOf
import com.otusfoss.core.json.types.patchPath
import kotlinx.datetime.LocalDateTime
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
            (parsed.isCancellation && (stored == null || !stored.isNewerThan(parsed)))

    private val me = invitedDate(current).participation(identities)

    /**
     * The user's participation in the current event. A newer file of the same sequence changes
     * nothing they answered to, so it keeps the stored answer.
     */
    public val participation: String? =
        (stored?.takeIf { it.sequence == current.sequence }?.let { invitedDate(it).participation(identities) } ?: me)
            ?.value
            ?.participationStatus

    /** Whether the user is asked to answer, and not only handed an event to keep. */
    public val asksForAnswer: Boolean = me != null && !parsed.isPublished

    /** Whether the user sent this themselves, so there is nothing to answer. */
    public val ownEvent: Boolean =
        !parsed.isPublished &&
            identities.any { it.calendarAddress.isSameAddress(parsed.organizer.orEmpty()) }

    /**
     * [event] as the user is invited to it: the first date of its series that names them when the series
     * itself does not, else the event.
     */
    public fun invitedDate(event: CalendarEvent): CalendarEvent {
        val series = event.takeIf { it.participation(identities) == null && it.isRecurring }?.let(Series::of)
        return series
            ?.overrides
            ?.keys
            ?.sorted()
            ?.asSequence()
            ?.map { CalendarEvent(series.occurrence(it)) }
            ?.firstOrNull { it.participation(identities) != null }
            ?: event
    }

    /**
     * What puts the event into the calendar [calendarId] with the user's [answer], or none for null:
     * the object to create when nothing is stored, else a patch of the stored event with what the file
     * changed. The patch is empty when there is nothing to change, and for an [answer] to a stored
     * event the user is no longer invited to, which then stays where it is. Send it with
     * [SendSchedulingMessages] so the organizer hears the answer.
     */
    public fun saving(
        calendarId: String,
        answer: ParticipationStatus?,
    ): JsonObject {
        val target = "calendarIds" to JsonObject(mapOf(calendarId to JsonPrimitive(true)))
        val answered = if (answer == null) parsed else parsed.edited { answer(identities, answer) }
        if (stored == null) return JsonObject(answered.storableProperties + target)
        val patch = if (brings) answered.changing(stored) else answerPatch(stored, answer)
        val placed = if (calendarId in stored.calendarIds) patch else patch + target
        // Someone no longer invited has nothing to answer, so the event also stays where it is.
        return JsonObject(if (answer != null && me == null) emptyMap() else placed)
    }

    /**
     * Only the user's own status, on the series and on the dates that have their own, so nobody else's
     * answer is touched.
     */
    private fun answerPatch(
        stored: CalendarEvent,
        answer: ParticipationStatus?,
    ): Map<String, JsonElement> {
        if (me == null || answer == null) return emptyMap()
        // Said also when the event already has it, so a repeated answer is not an empty request.
        val series =
            stored
                .participation(identities)
                ?.let { "participants/${patchPath(it.key)}/$PARTICIPATION_STATUS" to JsonPrimitive(answer.value) }
        return listOfNotNull(series).toMap() + eventPatch(stored, stored.edited { answer(identities, answer) })
    }
}

/** What this file changes in the [stored] event, leaving the user's own settings, such as alerts, alone. */
private fun CalendarEvent.changing(stored: CalendarEvent): Map<String, JsonElement> {
    val next = keepingDates(stored)
    val changed = (next.storableProperties - USERS_OWN).filter { (name, value) -> stored.json[name] != value }
    val removed = CLEARABLE.filter { it in stored.json && it !in next.json }
    return changed + removed.associateWith { JsonNull }
}

/** This version of a series, with what the user set for single dates of the [stored] one that it still has. */
private fun CalendarEvent.keepingDates(stored: CalendarEvent): CalendarEvent {
    val series = Series.of(this)
    val kept =
        Series
            .of(stored)
            ?.overrides
            .orEmpty()
            .mapNotNull { (id, before) -> series?.keeping(id, before) }
    if (kept.isEmpty()) return this
    val overrides = (json[OVERRIDES] as? JsonObject).orEmpty() + kept
    return CalendarEvent(JsonObject(json + (OVERRIDES to JsonObject(overrides))))
}

/** The override of [id] with what the user set [before], when there is some and the date is still there. */
private fun Series.keeping(
    id: LocalDateTime,
    before: Override,
): Pair<String, JsonObject>? {
    val own = before.patch.filterKeys { tokensOf(it).firstOrNull() in USERS_OWN }
    val date = overrides[id]
    val there = date?.excluded != true && (date != null || !isAdded(id))
    return (keyOf(id) to JsonObject(date?.patch.orEmpty() + own)).takeIf { own.isNotEmpty() && there }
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
        "timeZone",
        "duration",
    )
