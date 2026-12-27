package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.EventDuration
import com.otusfoss.core.jmap.calendars.clock
import com.otusfoss.core.jmap.calendars.duration
import com.otusfoss.core.jmap.calendars.eventDuration
import com.otusfoss.core.jmap.calendars.from
import com.otusfoss.core.jmap.calendars.period
import com.otusfoss.core.jmap.calendars.shownIn
import com.otusfoss.core.jmap.calendars.text
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atTime
import kotlinx.datetime.plus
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
        // An invitation can say that one date lasts for centuries, and a search that far back runs out of memory.
        return from.plusDays(-lasts.coerceIn(0, LONGEST_LOOKBACK) - ZONE_MARGIN)..to.plusDays(ZONE_MARGIN)
    }
}

/** The occurrences the rule gives, without those an override changes. They share one time zone. */
private fun Series.ruled(
    days: Days,
    zone: TimeZone,
): List<EventOccurrence> {
    val duration = event.duration
    val shown = event.shownIn(zone)
    val own = event.clock(shown)
    if (duration == null || own == null) return emptyList()
    val candidates = days.candidates(duration)
    return expansion
        .between(candidates.start, candidates.endInclusive)
        .filterNot { it in overrides }
        .map { id ->
            val period = duration.from(id, own, shown)
            EventOccurrence(id, CalendarEvent(instance(id)), period.start, period.end)
        }.toList()
}

/**
 * The occurrences with an override. An old series can have moved hundreds of them, and building an
 * event is what costs, so only those that can touch the days are built.
 */
private fun Series.overridden(
    days: Days,
    zone: TimeZone,
): List<EventOccurrence> {
    val duration = event.duration
    val usual = days.candidates(duration)
    // An override that does not fit is ignored, so one that moves still counts at its own date too.
    return overrides
        .filter { (id, override) ->
            !override.excluded && (id.date in usual || (override.moves && days.canHold(id, override, duration)))
        }.mapNotNull { (id, _) -> occurrenceOf(id, CalendarEvent(occurrence(id)), zone) }
}

/** Whether the start and length that [override] sets can reach these days, read from its patch alone. */
private fun Days.canHold(
    id: LocalDateTime,
    override: Override,
    usual: EventDuration?,
): Boolean {
    val start = override.patch.text(START)?.toLocalDateTimeOrNull() ?: id
    val duration = override.patch.text("duration")?.let(::eventDuration) ?: usual
    return start.date in candidates(duration)
}

private fun occurrenceOf(
    id: LocalDateTime?,
    event: CalendarEvent,
    zone: TimeZone,
): EventOccurrence? = event.period(zone)?.let { EventOccurrence(id, event, it.start, it.end) }

// Two zones are at most 26 hours apart, so a day moves by two dates at most.
private const val ZONE_MARGIN = 2
private const val LONGEST_LOOKBACK = 366
