package com.otusfoss.core.jmap.calendars

import com.otusfoss.core.jmap.GetMethod
import com.otusfoss.core.jmap.JmapJson
import com.otusfoss.core.jmap.SetMethod
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

class CalendarTest {
    /** The user's own calendar, and one eli6 shared with them for reading, as Stalwart 1.2.2 answers. */
    private val answer =
        """
        {"accountId": "z", "state": "sai", "notFound": [], "list": [
          {"id": "c", "name": "Studio", "description": null, "color": "#d94f70", "sortOrder": 3, "isSubscribed": true,
           "isVisible": true, "isDefault": true, "includeInAvailability": "all", "timeZone": null, "shareWith": null,
           "defaultAlertsWithTime": {"a1": {"@type": "Alert", "action": "display",
             "trigger": {"@type": "OffsetTrigger", "offset": "-PT15M", "relativeTo": "start"}}},
           "defaultAlertsWithoutTime": {"a2": {"@type": "Alert", "action": "display",
             "trigger": {"@type": "OffsetTrigger", "offset": "-P1D", "relativeTo": "start"}}},
           "myRights": {"mayReadFreeBusy": true, "mayReadItems": true, "mayWriteAll": true, "mayWriteOwn": true,
             "mayUpdatePrivate": true, "mayRSVP": true, "mayShare": true, "mayDelete": true, "maySetMetadata": true}},
          {"id": "b", "name": "Alex", "color": null, "sortOrder": 0, "isSubscribed": false, "isVisible": true,
           "isDefault": true, "defaultAlertsWithTime": {}, "defaultAlertsWithoutTime": {},
           "myRights": {"mayReadFreeBusy": true, "mayReadItems": true, "mayWriteAll": false, "mayWriteOwn": false,
             "mayUpdatePrivate": false, "mayRSVP": false, "mayShare": false, "mayDelete": false}}]}
        """

    private val calendars = GetMethod(CalendarType, "z").decode(parse(answer)).list

    @Test
    fun readsEveryRight() {
        val all =
            CalendarRights(
                mayReadItems = true,
                mayWriteAll = true,
                mayReadFreeBusy = true,
                mayWriteOwn = true,
                mayUpdatePrivate = true,
                mayRSVP = true,
                mayShare = true,
                mayDelete = true,
            )
        assertEquals(all, calendars[0].myRights)
        assertEquals(CalendarRights(mayReadItems = true, mayReadFreeBusy = true), calendars[1].myRights)
    }

    @Test
    fun anUnsubscribedCalendarDoesNotShowEvenWhenVisible() =
        assertEquals(listOf(true, false), calendars.map { it.isShown })

    @Test
    fun readsWhichEventsCountAsBusyTime() =
        assertEquals(listOf("all", null), calendars.map { it.includeInAvailability })

    @Test
    fun readsDefaultAlertsWithAndWithoutTime() {
        assertEquals(listOf(15.minutes), calendars[0].defaultAlerts(allDay = false).values.map { it.before })
        assertEquals(listOf(1.days), calendars[0].defaultAlerts(allDay = true).values.map { it.before })
        assertEquals(emptyMap(), calendars[1].defaultAlerts(allDay = false))
    }

    @Test
    fun survivesBeingStoredAndReadAgain() {
        val stored = calendars.map { JmapJson.encodeToString(Calendar.serializer(), it) }
        assertEquals(calendars, stored.map { JmapJson.decodeFromString(Calendar.serializer(), it) })
    }

    @Test
    fun ordersBySortOrderThenName() =
        assertEquals(listOf("Alex", "Studio"), calendars.sortedWith(CalendarOrder).map { it.name })

    @Test
    fun patchesOnlyWhatIsNamed() {
        assertEquals(parse("""{"name": "Team"}"""), calendarPatch { name("Team") })
        assertEquals(parse("""{"color": "teal"}"""), calendarPatch { color("teal") })
        assertEquals(parse("""{"color": null}"""), calendarPatch { color(null) })
        assertEquals(parse("""{"isVisible": false}"""), calendarPatch { shown(false) })
        assertEquals(parse("""{"isVisible": true, "isSubscribed": true}"""), calendarPatch { shown(true) })
    }

    @Test
    fun createsACalendarAsTheDefaultOne() {
        val create = mapOf("new" to calendarPatch { name("Team") })
        val method = SetMethod(CalendarType, "z", create, extra = onSuccessSetIsDefault("#new"))
        val arguments = method.arguments()
        assertEquals(JsonPrimitive("#new"), arguments["onSuccessSetIsDefault"])
        assertEquals(parse("""{"new": {"name": "Team"}}"""), arguments["create"])
    }

    @Test
    fun readsTheNewAndTheOldDefaultFromTheAnswer() {
        val method = SetMethod(CalendarType, "z", extra = onSuccessSetIsDefault("c"))
        val changed =
            """{"accountId": "z", "oldState": "sam", "newState": "saq",
                "updated": {"c": {"isDefault": true}, "b": {"isDefault": false}}}"""
        assertEquals(setOf("c", "b"), method.decode(parse(changed)).updated.keys)
        // Stalwart ignores an id it does not know, and says nothing.
        val ignored = """{"accountId": "z", "oldState": "sau", "newState": "sau"}"""
        assertNull(method.decode(parse(ignored)).firstError)
    }

    @Test
    fun asksTheServerToTellThePeople() {
        val method = SetMethod(CalendarEventType, "z", destroy = listOf("d"), extra = SendSchedulingMessages)
        assertEquals(JsonPrimitive(true), method.arguments()["sendSchedulingMessages"])
        assertEquals(JsonArray(listOf(JsonPrimitive("d"))), method.arguments()["destroy"])
    }
}
