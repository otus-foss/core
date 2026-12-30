package com.otusfoss.core.jmap.calendars

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive

/**
 * The `extra` of a `CalendarEvent/set` whose change people should hear of (section 5.9.2): the
 * server invites, updates, and cancels the participants of the user's own event, and sends the
 * user's answer to the organizer of another's. Without it nobody is told.
 */
public val SendSchedulingMessages: Map<String, JsonElement> = mapOf("sendSchedulingMessages" to JsonPrimitive(true))

/**
 * The `extra` of a `Calendar/set` that makes [calendarId] its account's default calendar, or `#`
 * and a creation id for one the same call creates. A server ignores an id it cannot make the
 * default, without an error: only `updated` or `created` says that it did.
 */
public fun onSuccessSetIsDefault(calendarId: String): Map<String, JsonElement> =
    mapOf("onSuccessSetIsDefault" to JsonPrimitive(calendarId))
