package com.otusfoss.core.jmap.calendars

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

class EventEditTest {
    @Test
    fun aNewEventHoldsWhatWasSet() {
        val new =
            newEvent("b") {
                uid("u1")
                title("Review")
                time(at(14, 9), at(14, 10, 30), zurich)
                place("Studio 3")
                reminders(listOf(15.minutes))
            }
        assertEquals(
            parse(
                """
                {"@type": "Event", "calendarIds": {"b": true}, "uid": "u1", "title": "Review",
                 "start": "2026-10-14T09:00:00", "duration": "PT1H30M", "timeZone": "Europe/Zurich",
                 "locations": {"l1": {"@type": "Location", "name": "Studio 3"}},
                 "alerts": {"r1": {"@type": "Alert", "trigger": {"@type": "OffsetTrigger", "offset": "-PT15M"},
                                   "action": "display"}}}
                """,
            ),
            new.json,
        )
    }

    @Test
    fun aNewEventLeavesOutWhatIsEmpty() {
        val new =
            newEvent("b") {
                title("")
                place("")
                reminders(emptyList())
                repeat(null)
                people(eli, emptyMap())
            }
        assertEquals(parse("""{"@type": "Event", "calendarIds": {"b": true}}"""), new.json)
    }

    @Test
    fun settingWhatIsThereSendsNothing() {
        val same =
            organized.patchFor {
                title("Review")
                calendar("b")
                time(at(14, 11), at(14, 12), zurich)
                place("")
                repeat(null)
                reminders(emptyList())
                people(eli, mapOf("eli6@cal.test" to "Alex Weber"))
            }
        assertEquals(parse("{}"), same)
    }

    @Test
    fun aPatchNamesOnlyWhatChanged() {
        val patch =
            organized.patchFor {
                title("Design review")
                calendar("c")
            }
        assertEquals(parse("""{"title": "Design review", "calendarIds": {"c": true}}"""), patch)
    }

    @Test
    fun namesTheFirstPlaceAndKeepsTheOthers() {
        val event =
            event(
                """{"locations": {"a": {"coordinates": "geo:47,8"}, "b": {"name": "Atrium", "coordinates": "geo:1,2"},
                    "c": {"name": "Cafe"}}, "mainLocationId": "b"}""",
            )
        assertEquals(listOf("Atrium", "Cafe"), event.places)
        val renamed = event.edited { place("Studio 3") }
        assertEquals(listOf("Studio 3", "Cafe"), renamed.places)
        assertEquals(setOf("locations"), eventPatch(event, renamed).keys)
        val removed = event.edited { place(" ") }
        assertEquals(listOf("Cafe"), removed.places)
        assertEquals(null, removed.json["mainLocationId"])
    }

    @Test
    fun aRuleSetAgainWithItsTypeIsTheSameRule() {
        // Stalwart returns a rule without the `@type` it was sent with.
        val weekly = event("""{"recurrenceRule": {"frequency": "weekly"}}""")
        assertEquals(
            parse("{}"),
            weekly.patchFor { repeat(parse("""{"@type": "RecurrenceRule", "frequency": "weekly"}""")) },
        )
    }

    @Test
    fun endingARepetitionDropsItsExceptions() {
        val weekly =
            event(
                """{"recurrenceRule": {"frequency": "weekly"},
                    "recurrenceOverrides": {"2026-10-21T09:00:00": {"excluded": true}}}""",
            )
        assertEquals(
            parse("""{"recurrenceRule": null, "recurrenceOverrides": null}"""),
            weekly.patchFor { repeat(null) },
        )
    }

    @Test
    fun endingARepetitionAlsoDropsDatesThatNoRuleGives() {
        val added = event("""{"recurrenceOverrides": {"2026-10-21T09:00:00": {}}}""")

        assertEquals(parse("""{"recurrenceOverrides": null}"""), added.patchFor { repeat(null) })
    }

    @Test
    fun remindersReplaceTheAlertsTheAppsCanMake() {
        val event =
            event(
                """
                {"alerts": {
                  "keep": {"trigger": {"offset": "-PT15M"}, "acknowledged": "2026-10-13T08:45:00Z"},
                  "drop": {"trigger": {"offset": "-PT1H"}},
                  "end": {"trigger": {"offset": "-PT15M", "relativeTo": "end"}},
                  "mail": {"action": "email", "trigger": {"offset": "-PT5M"}},
                  "fixed": {"trigger": {"@type": "AbsoluteTrigger", "when": "2026-10-14T08:00:00Z"}}}}
                """,
            )
        val changed = event.edited { reminders(listOf(15.minutes, 1.days, Duration.ZERO, 1.days)) }
        assertEquals(setOf("keep", "end", "mail", "fixed", "r1", "r2"), changed.alerts.keys)
        assertEquals(event.alerts.getValue("keep"), changed.alerts.getValue("keep"))
        assertEquals("-P1D", changed.alerts.getValue("r1").offset())
        assertEquals("PT0S", changed.alerts.getValue("r2").offset())
    }

    @Test
    fun alertsAfterTheStartOrFromTheEndStay() {
        val event =
            event(
                """
                {"alerts": {
                  "early": {"trigger": {"offset": "-PT5M"}},
                  "late": {"trigger": {"offset": "PT10M"}},
                  "end": {"trigger": {"offset": "-PT2M", "relativeTo": "end"}}}}
                """,
            )
        val changed = event.edited { reminders(listOf(15.minutes)) }
        assertEquals(setOf("late", "end", "r1"), changed.alerts.keys)
        assertEquals(event.alerts.getValue("late"), changed.alerts.getValue("late"))
        assertEquals(setOf("late", "end"), event.edited { reminders(emptyList()) }.alerts.keys)
    }

    @Test
    fun removingEveryReminderRemovesTheProperty() {
        val event = event("""{"alerts": {"a": {"trigger": {"offset": "-PT5M"}}}}""")
        assertEquals(parse("""{"alerts": null}"""), event.patchFor { reminders(emptyList()) })
    }

    // Stalwart drops an alert that comes back, while switching off, under the id of a default it showed.
    @Test
    fun leavingTheDefaultAlertsSaysTheAlertsAnewUnderNewIds() {
        // The read shows the calendar's default here, and hides what the event itself holds.
        val event =
            event("""{"useDefaultAlerts": true, "alerts": {"d1": {"trigger": {"offset": "-PT30M"}}}}""")
        assertEquals(
            parse("""{"useDefaultAlerts": false, "alerts": {"r1": {"trigger": {"offset": "-PT30M"}}}}"""),
            event.patchFor { reminders(listOf(30.minutes)) },
        )
        val mail = """{"action": "email", "trigger": {"offset": "-PT1H"}}"""
        val two =
            event("""{"useDefaultAlerts": true, "alerts": {"r1": {"trigger": {"offset": "-PT30M"}}, "m": $mail}}""")
        val kept = two.edited { reminders(listOf(30.minutes)) }
        assertEquals(setOf("r2", "r3"), kept.alerts.keys)
        val none = event("""{"useDefaultAlerts": true}""")
        assertEquals(
            parse("""{"useDefaultAlerts": false, "alerts": null}"""),
            none.patchFor { reminders(emptyList()) },
        )
    }

    private fun EventAlert.offset() =
        json
            .getValue("trigger")
            .toString()
            .substringAfter("\"offset\":\"")
            .substringBefore('"')
}
