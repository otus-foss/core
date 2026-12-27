package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.calendars.recurrence.toLocalDateTimeOrNull
import kotlinx.datetime.toInstant
import kotlin.time.Instant

/**
 * Whether a file of [type] called [name] is a calendar file: a `text/calendar` part, or a file of
 * the iCalendar type or extensions (RFC 5545, section 8.1). An iTIP part's `method=` sits in its
 * Content-Type parameters, which JMAP's `type` leaves out (RFC 8621, section 4.1.4), so the type
 * alone marks it. Some senders label the file `application/ics` or only name it, which the other
 * checks catch.
 */
public fun isCalendarFile(
    type: String,
    name: String = "",
): Boolean {
    val mediaType = type.substringBefore(';').trim().lowercase()
    return mediaType in CALENDAR_TYPES || name.substringAfterLast('.', "").lowercase() in CALENDAR_EXTENSIONS
}

/**
 * The event of a file: the master of its one `uid`, else its first occurrence. Null for a file with
 * several events, or with none that has a `uid`.
 */
public fun List<CalendarEvent>.singleEvent(): CalendarEvent? =
    takeIf { events -> events.mapNotNull { it.uid }.distinct().size == 1 }
        ?.let { events -> events.firstOrNull { it.recurrenceId == null } ?: events.first() }

/** Whether the file only tells of an event, so nobody is asked anything. */
public val CalendarEvent.isPublished: Boolean get() = method == "publish"

/** Whether the file asks the people it names to answer, as an invitation and its updates do. */
public val CalendarEvent.isRequest: Boolean get() = method == "request"

/** Whether the file calls an event off. */
public val CalendarEvent.isCancellation: Boolean get() = method == "cancel"

/**
 * Whether this version of an event is newer than [other] (RFC 5546, section 2.1.5). Where one of them
 * has no `updated`, only the sequence is left to compare.
 */
public fun CalendarEvent.isNewerThan(other: CalendarEvent): Boolean =
    sequence > other.sequence ||
        (sequence == other.sequence && other.updated.isNotEmpty() && updated > other.updated)

/**
 * Whether this and [other] name the same occurrence of a series. Where both name a time zone they are
 * compared as moments, since one may give in UTC what the other gives on the series' own clock.
 */
public fun CalendarEvent.isSameOccurrence(other: CalendarEvent): Boolean {
    val own = recurrenceId
    val theirs = other.recurrenceId
    if (own == null || theirs == null) return false
    val moment = momentOf(own)
    val theirMoment = other.momentOf(theirs)
    return if (moment == null || theirMoment == null) own == theirs else moment == theirMoment
}

private fun CalendarEvent.momentOf(recurrenceId: String): Instant? {
    val zone = (json.text("recurrenceIdTimeZone") ?: timeZone)?.let(::zoneOrNull) ?: return null
    return recurrenceId.toLocalDateTimeOrNull()?.toInstant(zone)
}

private val CALENDAR_TYPES = setOf("text/calendar", "application/ics")
private val CALENDAR_EXTENSIONS = setOf("ics", "ifb")
