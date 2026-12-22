package com.otusfoss.core.jmap.calendars

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.IllegalTimeZoneException
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/** When an event starts and ends, as local times in the zone it was asked for. */
public data class EventPeriod(
    val start: LocalDateTime,
    val end: LocalDateTime,
)

/**
 * When this event happens for someone in [zone]. An event without a time zone, and one that lasts
 * whole days, keeps its local time everywhere. Null when the start, duration, or time zone does not
 * read, since a guess would show a wrong time.
 */
public fun CalendarEvent.period(zone: TimeZone): EventPeriod? {
    val start = json.text("start")?.let(LocalDateTime.Formats.ISO::parseOrNull)
    val duration = eventDuration(json.text("duration") ?: NO_TIME)
    val named = timeZone.takeUnless { allDay }
    val own = if (named == null) zone else zoneOrNull(named)
    if (start == null || duration == null || own == null) return null
    val starts = start.toInstant(own)
    val ends = starts.plus(duration.days, DateTimeUnit.DAY, own) + duration.time
    return EventPeriod(starts.toLocalDateTime(zone), ends.toLocalDateTime(zone))
}

internal fun zoneOrNull(id: String): TimeZone? =
    try {
        TimeZone.of(id)
    } catch (expected: IllegalTimeZoneException) {
        null
    }

/** Whole [days], which follow the calendar over a clock change, and an exact [time] after them. */
internal data class EventDuration(
    val days: Int,
    val time: Duration,
)

/** Reads a JSCalendar Duration, such as `PT1H30M`, `P1D`, or `P2W`; null when it is not one. */
internal fun eventDuration(text: String): EventDuration? {
    val parts = DURATION.matchEntire(text)?.groupValues?.drop(1)
    val numbers = parts?.mapNotNull { it.ifEmpty { "0" }.toIntOrNull() }
    if (numbers == null || numbers.size < parts.size) return null
    val (weeks, days) = numbers
    val (hours, minutes, seconds) = numbers.drop(2)
    return EventDuration(weeks * DAYS_IN_WEEK + days, hours.hours + minutes.minutes + seconds.seconds)
}

private val DURATION = Regex("""P(?:(\d+)W)?(?:(\d+)D)?(?:T(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)(?:\.\d+)?S)?)?""")
private const val NO_TIME = "PT0S"
private const val DAYS_IN_WEEK = 7
