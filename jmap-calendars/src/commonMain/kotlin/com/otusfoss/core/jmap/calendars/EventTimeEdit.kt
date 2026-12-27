package com.otusfoss.core.jmap.calendars

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.daysUntil
import kotlinx.datetime.format.char
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.time.Duration

/** Makes the event last whole days, from [first] to the day before [end]. */
internal fun MutableMap<String, JsonElement>.lastDays(
    first: LocalDate,
    end: LocalDate,
) {
    put("showWithoutTime", JsonPrimitive(true))
    put("start", JsonPrimitive("${first}T00:00:00"))
    put("duration", JsonPrimitive("P${first.daysUntil(end).coerceAtLeast(1)}D"))
    remove("timeZone")
    remove("endTimeZone")
}

/** Makes the event last from [start] to [end] in [zone], written in the event's own time zone. */
internal fun MutableMap<String, JsonElement>.lastTime(
    start: LocalDateTime,
    end: LocalDateTime,
    zone: TimeZone,
) {
    val before = CalendarEvent(JsonObject(this))
    val floats = !before.allDay && before.timeZone == null && "start" in this
    val kept = before.timeZone?.takeUnless { before.allDay }
    val own = kept?.let(::zoneOrNull)
    val from = start.toInstant(zone)
    put("start", JsonPrimitive(LOCAL_DATE_TIME.format(from.toLocalDateTime(own ?: zone))))
    // A start the clock skips moves forward, and the event keeps the length that was picked.
    val skipped = from.toLocalDateTime(zone) != start
    lastFor(if (skipped) end.toInstant(TimeZone.UTC) - start.toInstant(TimeZone.UTC) else end.toInstant(zone) - from)
    if (!floats) put("timeZone", JsonPrimitive(if (own != null) kept else zone.ianaId()))
    if (before.allDay) put("showWithoutTime", JsonPrimitive(false))
}

/**
 * Makes the event last until [end] in [zone] and leaves its start as it is written. What the clock
 * shows cannot say that start when the clock skips it or shows it twice.
 */
internal fun MutableMap<String, JsonElement>.lastUntil(
    end: LocalDateTime,
    zone: TimeZone,
) {
    val from = CalendarEvent(JsonObject(this)).startsAt(zone) ?: return
    lastFor(end.toInstant(zone) - from)
}

// Exact time and no days, which would stretch or shrink over a clock change.
private fun MutableMap<String, JsonElement>.lastFor(length: Duration) {
    put("duration", JsonPrimitive(length.coerceAtLeast(Duration.ZERO).toIsoString()))
}

/** A device set to plain UTC names its zone `Z` or `UTC`, which JSCalendar does not take. */
private fun TimeZone.ianaId(): String = if (id == "Z" || id == "UTC") "Etc/UTC" else id

private val LOCAL_DATE_TIME =
    LocalDateTime.Format {
        date(LocalDate.Formats.ISO)
        char('T')
        hour()
        char(':')
        minute()
        char(':')
        second()
    }
