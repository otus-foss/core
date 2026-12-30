package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlinx.serialization.json.JsonObject

/** What "this and future events" sends, in one request. */
public data class SeriesSplit(
    /** The `/set` patch of the event that was split. */
    public val patch: JsonObject,
    /**
     * The event to create for this and the later occurrences. Null when the split is at the first
     * occurrence, so [patch] changes the whole event.
     */
    public val following: CalendarEvent?,
)
