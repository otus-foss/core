package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.calendars.recurrence.toLocalDateTimeOrNull
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.IllegalTimeZoneException
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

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
    val start = localStart
    val duration = duration
    val shown = shownIn(zone)
    val own = clock(shown)
    return if (start == null || duration == null || own == null) null else duration.from(start, own, shown)
}

/** The moment it starts for someone in [zone]; null when the start or its time zone does not read. */
internal fun CalendarEvent.startsAt(zone: TimeZone): Instant? =
    clock(shownIn(zone))?.let { own -> localStart?.toInstant(own) }

private val CalendarEvent.localStart: LocalDateTime?
    get() = json.text("start")?.toLocalDateTimeOrNull()

/** How long it lasts; no time without a duration, and null when that does not read. */
internal val CalendarEvent.duration: EventDuration? get() = eventDuration(json.text("duration") ?: NO_TIME)

/**
 * The zone to read its times in for someone in [zone]. Whole days are plain dates, so they are worked
 * out in UTC, which never skips a midnight as Santiago or Cairo do when their clocks move.
 */
internal fun CalendarEvent.shownIn(zone: TimeZone): TimeZone = if (allDay) TimeZone.UTC else zone

/**
 * The time zone its local times are in: its own, or [zone] when it has none or lasts whole days.
 * Null when its own does not read.
 */
internal fun CalendarEvent.clock(zone: TimeZone): TimeZone? {
    val own = timeZone.takeUnless { allDay } ?: return zone
    return zoneOrNull(own)
}

/** The period this long that begins at [start] in the time zone [own], for someone in [zone]. */
internal fun EventDuration.from(
    start: LocalDateTime,
    own: TimeZone,
    zone: TimeZone,
): EventPeriod {
    val starts = start.toInstant(own)
    // Days go onto the written time, which the clock may skip on the first day alone. Adding none still looks up
    // the time zone, which counts when a series has thousands of occurrences.
    val lastDay =
        if (days == 0) {
            starts
        } else {
            start.date
                .plus(days, DateTimeUnit.DAY)
                .atTime(start.time)
                .toInstant(own)
        }
    return EventPeriod(starts.toLocalDateTime(zone), (lastDay + time).toLocalDateTime(zone))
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
    val numbers = parts?.dropLast(1)?.mapNotNull { it.ifEmpty { "0" }.toIntOrNull() }
    if (numbers == null || numbers.size < parts.size - 1) return null
    val (weeks, days) = numbers
    val (hours, minutes, seconds) = numbers.drop(2)
    val fraction = "0${parts.last()}".toDouble().seconds
    return EventDuration(weeks * DAYS_IN_WEEK + days, hours.hours + minutes.minutes + seconds.seconds + fraction)
}

private val DURATION = Regex("""P(?!$)(?:(\d+)W)?(?:(\d+)D)?(?:T(?=\d)(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)(\.\d+)?S)?)?""")
private const val NO_TIME = "PT0S"
private const val DAYS_IN_WEEK = 7
