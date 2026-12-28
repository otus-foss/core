package com.otusfoss.core.jmap.calendars

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlin.time.Duration

/** A new event in the calendar [calendarId], whose [CalendarEvent.json] a `/set` creates. */
public fun newEvent(
    calendarId: String,
    build: EventBuilder.() -> Unit,
): CalendarEvent =
    CalendarEvent(JsonObject(mapOf("@type" to JsonPrimitive("Event")))).edited {
        calendar(calendarId)
        build()
    }

/**
 * This event with what [build] changes; everything else stays. Send what differs with [eventPatch].
 *
 * ```
 * val moved = event.edited {
 *     time(start, end, zone)
 *     askAgain()
 * }
 * ```
 */
public fun CalendarEvent.edited(build: EventBuilder.() -> Unit): CalendarEvent = EventBuilder(json).apply(build).event

/**
 * Changes the parts of an event the apps edit. A call that names what the event already has leaves
 * it as it was written, such as a duration of `P1W`.
 */
public class EventBuilder internal constructor(
    json: JsonObject,
) {
    private val json: MutableMap<String, JsonElement> = json.toMutableMap()

    internal val event: CalendarEvent get() = CalendarEvent(JsonObject(json))

    /** The id of a new event across servers. A second creation with the same one is refused. */
    public fun uid(uid: String) {
        json["uid"] = JsonPrimitive(uid)
    }

    /** Puts it in the calendar [id] and no other. */
    public fun calendar(id: String) {
        if (event.calendarIds != setOf(id)) json["calendarIds"] = JsonObject(mapOf(id to JsonPrimitive(true)))
    }

    public fun title(title: String) {
        if (title != event.title) json["title"] = JsonPrimitive(title)
    }

    /**
     * From [start] to [end] as a clock in [zone] shows them. An event keeps its own time zone, or
     * none when it floats; a new one, and one that lasted whole days, takes [zone]. With [allDay]
     * it lasts from the day of [start] to the midnight [end], in every zone. A [start] that is the
     * one it shows now leaves the stored start alone.
     */
    public fun time(
        start: LocalDateTime,
        end: LocalDateTime,
        zone: TimeZone,
        allDay: Boolean = false,
    ) {
        val shown = event.period(zone).takeIf { event.allDay == allDay }
        when {
            shown == EventPeriod(start, end) -> return
            allDay -> json.lastDays(start.date, end.date)
            shown?.start == start -> json.lastUntil(end, zone)
            else -> json.lastTime(start, end, zone)
        }
    }

    /** Names the first location [name], or removes it for a blank one. Other locations stay. */
    public fun place(name: String) {
        if (name != event.place.orEmpty()) json.namePlace(name)
    }

    /**
     * Repeats it by the JSCalendar `RecurrenceRule` [rule], or once for null, which drops its
     * exceptions too.
     */
    public fun repeat(rule: JsonObject?) {
        // A series can have no rule and repeat on added dates alone.
        if (rule == null) {
            json.remove("recurrenceRule")
            json.remove("recurrenceOverrides")
            return
        }
        val current = json["recurrenceRule"] as? JsonObject
        if (rule.minus("@type") != current?.minus("@type")) json["recurrenceRule"] = rule
    }

    /**
     * Reminds [before] the start and no longer uses the calendar's default alerts. Alerts that are no
     * [EventAlert.isReminder] stay: emails, fixed times, and alerts after the start or from the end.
     * Call it only when the user changed the reminders.
     */
    public fun reminders(before: List<Duration>) {
        json.remind(before)
    }

    /**
     * Invites [people], their addresses and names, and takes back the invitation of everyone else.
     * Those already invited keep their answers. [organizer] is the user, who joins as the organizer
     * when the event has none. An event without people left keeps its organizer.
     */
    public fun people(
        organizer: ParticipantIdentity,
        people: Map<String, String?>,
    ) {
        json.invite(organizer, people)
    }

    /**
     * Answers for the user, one of [identities], for every occurrence of a series, also for those
     * that only an override invites them to.
     */
    public fun answer(
        identities: List<ParticipantIdentity>,
        status: ParticipationStatus,
    ) {
        json.answer(identities, status)
    }

    /**
     * Asks everyone but the organizer for an answer again, as after a new time. Stalwart keeps the
     * answers of a moved event.
     */
    public fun askAgain() {
        json.askAgain()
    }
}
