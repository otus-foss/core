package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.EventDuration
import com.otusfoss.core.jmap.calendars.EventPeriod
import com.otusfoss.core.jmap.calendars.eventDuration
import com.otusfoss.core.jmap.calendars.period
import com.otusfoss.core.jmap.calendars.text
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.IllegalTimeZoneException
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.JsonObject

/** Whether it is a series: it has a rule or overrides. An invitation to one occurrence is not. */
public val CalendarEvent.isRecurring: Boolean
    get() = recurrenceId == null && (json[RULE] is JsonObject || !(json[OVERRIDES] as? JsonObject).isNullOrEmpty())

/** The rule of a series. Null without one, and when it has parts this module does not expand. */
public val CalendarEvent.recurrence: RecurrenceRule?
    get() = (json[RULE] as? JsonObject)?.let { RecurrenceRule.fromJson(it) }

/**
 * Every occurrence that touches the days [from] to [to], both included, for someone in [zone],
 * ordered by start. An event without a time zone, and one that lasts whole days, keeps its local
 * times in every zone. A series whose rule repeats within a day, or does not read, shows its first
 * occurrence and what its overrides add. Empty when the start, duration, or time zone does not read.
 */
public fun CalendarEvent.occurrences(
    from: LocalDate,
    to: LocalDate,
    zone: TimeZone,
): List<EventOccurrence> {
    val days = Days(from, to)
    val found =
        if (isRecurring) {
            Series.of(this)?.let { it.ruled(days, zone) + it.overridden(days, zone) }.orEmpty()
        } else {
            listOfNotNull(occurrenceOf(null, this, zone))
        }
    return found
        .filter(days::isTouchedBy)
        .sortedWith(compareBy<EventOccurrence> { it.start }.thenBy { it.recurrenceId })
}

private class Days(
    val from: LocalDate,
    val to: LocalDate,
) {
    private val opens = from.atTime(0, 0)
    private val closes = to.plusDays(1).atTime(0, 0)

    // An event that ends at midnight does not reach into the day that midnight starts.
    fun isTouchedBy(occurrence: EventOccurrence): Boolean =
        occurrence.start < closes && (occurrence.end > opens || occurrence.start >= opens)

    /** The dates a series' own days can have for an occurrence this long to touch these days. */
    fun candidates(duration: EventDuration?): ClosedRange<LocalDate> {
        val lasts = duration?.let { it.days + it.time.inWholeDays.toInt() } ?: 0
        return from.plusDays(-lasts - ZONE_MARGIN)..to.plusDays(ZONE_MARGIN)
    }
}

private fun Series.duration(): EventDuration? = eventDuration(event.json.text("duration") ?: "PT0S")

/** The occurrences the rule gives, without those an override changes. They share one time zone. */
private fun Series.ruled(
    days: Days,
    zone: TimeZone,
): List<EventOccurrence> {
    val duration = duration()
    val named = event.timeZone.takeUnless { event.allDay }
    val own = if (named == null) zone else zoneOrNull(named)
    if (duration == null || own == null) return emptyList()
    val candidates = days.candidates(duration)
    return expansion
        .between(candidates.start, candidates.endInclusive)
        .filterNot { it in overrides }
        .map { id ->
            val period = periodAt(id, duration, own, zone)
            EventOccurrence(id, CalendarEvent(instance(id)), period.start, period.end)
        }.toList()
}

private fun Series.overridden(
    days: Days,
    zone: TimeZone,
): List<EventOccurrence> {
    val candidates = days.candidates(duration())
    return overrides
        .filter { (id, override) -> !override.excluded && (override.moves || id.date in candidates) }
        .mapNotNull { (id, _) -> occurrenceOf(id, CalendarEvent(occurrence(id)), zone) }
}

private fun occurrenceOf(
    id: LocalDateTime?,
    event: CalendarEvent,
    zone: TimeZone,
): EventOccurrence? = event.period(zone)?.let { EventOccurrence(id, event, it.start, it.end) }

// The same arithmetic as CalendarEvent.period, without reading the event's text again for each one.
private fun periodAt(
    local: LocalDateTime,
    duration: EventDuration,
    own: TimeZone,
    zone: TimeZone,
): EventPeriod {
    val starts = local.toInstant(own)
    val days = if (duration.days == 0) starts else starts.plus(duration.days, DateTimeUnit.DAY, own)
    val ends = days + duration.time
    return EventPeriod(starts.toLocalDateTime(zone), ends.toLocalDateTime(zone))
}

private fun zoneOrNull(id: String): TimeZone? =
    try {
        TimeZone.of(id)
    } catch (expected: IllegalTimeZoneException) {
        null
    }

// Two zones are at most 26 hours apart, so a day moves by two dates at most.
private const val ZONE_MARGIN = 2
