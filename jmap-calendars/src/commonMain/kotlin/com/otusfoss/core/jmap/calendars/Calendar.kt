package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapCapability
import com.otusfoss.core.jmap.JmapType
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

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
    /** The alerts of its events with a time that use the default ones, as Alert objects by id. */
    val defaultAlertsWithTime: Map<String, JsonObject>? = null,
    /** The same for events that last whole days. */
    val defaultAlertsWithoutTime: Map<String, JsonObject>? = null,
    /** Which of its events count as busy time: `all`, `attending`, or `none`; null when the server does not say. */
    val includeInAvailability: String? = null,
) {
    /** Whether its events show. A calendar the user is not subscribed to never does. */
    public val isShown: Boolean get() = isSubscribed && isVisible

    /** The alerts an event that uses the default ones takes from this calendar. */
    public fun defaultAlerts(allDay: Boolean): Map<String, EventAlert> =
        (if (allDay) defaultAlertsWithoutTime else defaultAlertsWithTime).orEmpty().mapValues { EventAlert(it.value) }
}

/** What the user may do with a [Calendar]. A missing right counts as not allowed. */
@Serializable
public data class CalendarRights(
    val mayReadItems: Boolean = false,
    /** May create, change, and destroy every event of the calendar, and move events into or out of it. */
    val mayWriteAll: Boolean = false,
    /** May see when its events keep someone busy, through `Principal/getAvailability`. */
    val mayReadFreeBusy: Boolean = false,
    /** May create, change, and destroy the events the user organizes, and those nobody does. */
    val mayWriteOwn: Boolean = false,
    /** May change what is the user's own on every event, such as its alerts. */
    val mayUpdatePrivate: Boolean = false,
    /** May change the user's own answer. */
    val mayRSVP: Boolean = false,
    /** May change who the calendar is shared with. */
    val mayShare: Boolean = false,
    /** May destroy the calendar itself. */
    val mayDelete: Boolean = false,
)

/** The display order of calendars (section 4): by [Calendar.sortOrder], then by name, then by id. */
public val CalendarOrder: Comparator<Calendar> =
    compareBy<Calendar> { it.sortOrder }
        .thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }
        .thenBy { it.id }

/** The `Calendar` data type; `Calendar/get` accepts null `ids`, so `JmapIds.All` fetches every one. */
public val CalendarType: JmapType<Calendar> =
    JmapType("Calendar", JmapCapability.CALENDARS, Calendar.serializer())
