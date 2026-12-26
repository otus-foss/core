package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.JmapJson
import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

internal val ZURICH = TimeZone.of("Europe/Zurich")

internal fun json(text: String): JsonObject = JmapJson.parseToJsonElement(text).jsonObject

internal fun event(text: String) = CalendarEvent(json(text))

/** A one-hour floating series called Standup, with the properties of [more] over it. */
internal fun series(
    start: String,
    rule: RecurrenceRule?,
    more: String = "{}",
): CalendarEvent {
    val base =
        buildJsonObject {
            put("id", "e1")
            put("uid", "u1")
            put("title", "Standup")
            put("start", start)
            put("duration", "PT1H")
            rule?.let { put("recurrenceRule", it.toJson()) }
        }
    return CalendarEvent(JsonObject(base + json(more)))
}

internal fun at(text: String): LocalDateTime = LocalDateTime.parse(text)

internal fun CalendarEvent.found(
    from: String,
    to: String,
    zone: TimeZone = ZURICH,
): List<EventOccurrence> = occurrences(LocalDate.parse(from), LocalDate.parse(to), zone)

/** Each occurrence from [from] to [to] as its start and title. */
internal fun CalendarEvent.titled(
    from: String,
    to: String,
    zone: TimeZone = ZURICH,
): List<String> = found(from, to, zone).map { "${it.start} ${it.event.title}" }

internal fun CalendarEvent.overrideKeys(): Set<String> = (json["recurrenceOverrides"] as? JsonObject)?.keys.orEmpty()

internal fun CalendarEvent.allOccurrences(
    id: String,
    changes: String,
): CalendarEvent = applying(patchedSeries(at(id), json(changes)))

/** The start dates of the occurrences from [from] to [to]. */
internal fun CalendarEvent.dates(
    from: String,
    to: String,
): List<String> = found(from, to).map { it.start.date.toString() }

/** The event after a `/set` patch, as the server would store it. */
internal fun CalendarEvent.applying(patch: JsonObject): CalendarEvent =
    CalendarEvent(checkNotNull(json.patched(patch)) { "the patch does not fit: $patch" })

internal fun days(vararg days: DayOfWeek): List<NDay> = days.map { NDay(it) }
