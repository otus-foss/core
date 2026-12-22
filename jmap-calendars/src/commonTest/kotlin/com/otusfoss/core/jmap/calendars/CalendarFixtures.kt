package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.JmapJson
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject

val zurich = TimeZone.of("Europe/Zurich")

fun parse(json: String): JsonObject = JmapJson.parseToJsonElement(json).jsonObject

fun event(json: String): CalendarEvent = CalendarEvent(parse(json))

fun at(
    day: Int,
    hour: Int,
    minute: Int = 0,
) = LocalDateTime(2026, 10, day, hour, minute)

/** The user, eli5, as `ParticipantIdentity/get` gives them. */
val eli = ParticipantIdentity("a", "Eli Baum", "mailto:eli5@cal.test", isDefault = true)

/**
 * An event eli5 organizes with eli6, as Stalwart 1.2.2 returns it: the participants keyed as sent,
 * and no `roles` for eli6.
 */
val organized =
    event(
        """
        {"@type": "Event", "version": "2.0", "id": "d", "uid": "72b8389d-1010-4a4e-a841-f3b30a716465",
         "calendarIds": {"b": true}, "title": "Review", "start": "2026-10-14T11:00:00", "duration": "PT1H",
         "timeZone": "Europe/Zurich", "sequence": 2, "isDraft": false, "isOrigin": true, "useDefaultAlerts": false,
         "created": "2026-12-21T23:33:20Z", "updated": "2026-12-21T23:33:36Z",
         "organizerCalendarAddress": "mailto:eli5@cal.test",
         "participants": {
           "me": {"@type": "Participant", "name": "Eli Baum", "calendarAddress": "mailto:eli5@cal.test",
                  "roles": {"owner": true}, "participationStatus": "accepted"},
           "x": {"@type": "Participant", "name": "Alex Weber", "calendarAddress": "mailto:eli6@cal.test",
                 "participationStatus": "accepted"}}}
        """,
    )

/** An event of the user alone, with nothing but what a `/get` always has. */
val plain =
    event(
        """
        {"@type": "Event", "version": "2.0", "id": "b", "uid": "72a46a6f-3a63-4e31-af92-70381901c2f4",
         "calendarIds": {"b": true}, "title": "Focus", "start": "2026-10-14T09:00:00", "duration": "PT30M",
         "timeZone": "Europe/Zurich", "isDraft": false, "isOrigin": true, "useDefaultAlerts": false}
        """,
    )

/** What [edit] would send for this event. */
fun CalendarEvent.patchFor(edit: EventBuilder.() -> Unit): JsonObject = eventPatch(this, edited(edit))
