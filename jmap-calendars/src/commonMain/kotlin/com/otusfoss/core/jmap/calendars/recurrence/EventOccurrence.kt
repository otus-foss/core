package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlinx.datetime.LocalDateTime

/** One time an event happens: a single event, or one occurrence of a series. */
public data class EventOccurrence(
    /**
     * The local date-time of the series that this occurrence stands for, which the edits take.
     * Null for a single event.
     */
    public val recurrenceId: LocalDateTime?,
    /** The event with its override applied. An occurrence of a series has no rule and no overrides. */
    public val event: CalendarEvent,
    /** When it starts, as a local time in the zone asked for. */
    public val start: LocalDateTime,
    /** When it ends, in the same zone. */
    public val end: LocalDateTime,
)
