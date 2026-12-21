package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.JmapType
import kotlinx.serialization.Serializable

/** A named collection of events (JMAP Calendars, section 4), with the properties the apps read. */
@Serializable
public data class Calendar(
    val id: String,
    val name: String = "",
    /** A CSS color, such as `#3d6fe3` or `teal`; null when the user picked none. */
    val color: String? = null,
    /** Lower values display first. */
    val sortOrder: Long = 0,
    /** Whether clients pick this calendar when nothing else decides. At most one per account is. */
    val isDefault: Boolean = false,
    /** Whether the user wants to see this calendar in their clients. */
    val isSubscribed: Boolean = false,
    /** Whether a subscribed calendar's events show now. */
    val isVisible: Boolean = true,
    val myRights: CalendarRights = CalendarRights(),
)

/** What the user may do with a [Calendar]. A missing right counts as not allowed. */
@Serializable
public data class CalendarRights(
    val mayReadItems: Boolean = false,
    /** May create, change, and destroy every event of the calendar, and move events into or out of it. */
    val mayWriteAll: Boolean = false,
)

/** The display order of calendars (section 4): by [Calendar.sortOrder], then by name, then by id. */
public val CalendarOrder: Comparator<Calendar> =
    compareBy<Calendar> { it.sortOrder }
        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
        .thenBy { it.id }

/** The `Calendar` data type; `Calendar/get` accepts null `ids`, so `JmapIds.All` fetches every one. */
public val CalendarType: JmapType<Calendar> =
    JmapType("Calendar", JmapCapability.CALENDARS, Calendar.serializer())

/** An address the user takes part in events as (section 3), such as `mailto:jane@example.com`. */
@Serializable
public data class ParticipantIdentity(
    val id: String,
    val name: String = "",
    val calendarAddress: String = "",
    val isDefault: Boolean = false,
)

public val ParticipantIdentityType: JmapType<ParticipantIdentity> =
    JmapType("ParticipantIdentity", JmapCapability.CALENDARS, ParticipantIdentity.serializer())
