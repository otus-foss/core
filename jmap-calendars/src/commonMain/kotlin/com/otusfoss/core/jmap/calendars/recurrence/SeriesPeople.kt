package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.EventParticipant
import com.otusfoss.core.jmap.calendars.ParticipantKeys
import com.otusfoss.core.jmap.calendars.isOrganizer
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject

/**
 * This series with what [changes], written for the occurrence at [edited], do to people: who they take
 * off leaves every date, who they add joins the series and every date, and what they alter about
 * someone the series has holds on every date. A date's own guests stay theirs.
 */
internal fun Series.withPeople(
    edited: LocalDateTime,
    changes: JsonObject,
): Series {
    val shown = occurrence(edited)
    val target = requireNotNull(shown.patched(changes)) { "the changes do not fit" }
    val change = PeopleChange(seats(shown[PARTICIPANTS]), seats(target[PARTICIPANTS]))
    if (change.isEmpty) return this
    val before = seats(event.json[PARTICIPANTS])
    val after = before.after(change, CalendarEvent(target), ParticipantKeys(event.json))
    val json = event.json.toMutableMap<String, JsonElement>()
    if (after.isEmpty()) json.remove(PARTICIPANTS) else json[PARTICIPANTS] = after.toParticipants()
    val dates = event.json[OVERRIDES] as? JsonObject
    val there = overrides[edited]?.key
    if (dates != null) {
        json[OVERRIDES] = dates.after { key -> DatePeople(change, before, after, edited = key == there) }
    }
    return Series(CalendarEvent(JsonObject(json)), start)
}

private fun JsonObject.after(people: (key: String) -> DatePeople): JsonObject =
    JsonObject(mapValues { (key, value) -> (value as? JsonObject)?.let(people(key)::on) ?: value })

// The series' own people after the change. One that gains someone gains the organizer too.
private fun List<Seat>.after(
    change: PeopleChange,
    target: CalendarEvent,
    keys: ParticipantKeys,
): List<Seat> {
    val kept = filterNot(change::removes).map { it.with(change.of(it)) }
    val organizer = seats(target.json[PARTICIPANTS]).firstOrNull { target.isOrganizer(EventParticipant(it.json)) }
    val joining = change.added + listOfNotNull(organizer?.takeIf { change.added.isNotEmpty() })
    return joining.fold(kept) { people, seat ->
        if (people.any(seat::isSame)) people else people + Seat(keys.of(seat), seat.json)
    }
}

private fun ParticipantKeys.of(seat: Seat): String = seat.address?.let(::of) ?: free(seat.key)

internal const val PARTICIPANTS = "participants"
