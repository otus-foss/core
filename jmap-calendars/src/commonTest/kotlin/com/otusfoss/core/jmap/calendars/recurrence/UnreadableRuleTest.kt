package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import com.otusfoss.core.jmap.calendars.text
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/** A rule the module does not expand keeps its parts and still ends where the series is split. */
class UnreadableRuleTest {
    private val split = at("2026-10-28T09:00:00")

    // Wednesdays at 9:00 from 14 October 2026, with `byHour`, which does not read.
    private fun hourly(more: String = "") =
        event(
            """
            {"uid": "u1", "title": "Standup", "start": "2026-10-14T09:00:00", "duration": "PT1H",
             "recurrenceRule": {"frequency": "weekly", "byHour": [9]$more},
             "recurrenceOverrides": {"2026-10-28T09:00:00": {"title": "Retro"}}}
            """,
        )

    private fun CalendarEvent.ruleAfter(patch: JsonObject) = applying(patch).json["recurrenceRule"]

    @Test
    fun deletingThisAndFutureEventsEndsTheRule() {
        val event = hourly()
        val patch = checkNotNull(event.endedBefore(split))
        assertEquals(
            json("""{"frequency": "weekly", "byHour": [9], "until": "2026-10-28T08:59:59"}"""),
            event.ruleAfter(patch),
        )
        assertEquals(emptySet(), event.applying(patch).overrideKeys())
    }

    @Test
    fun theOldRuleEndsAndTheNewSeriesKeepsItsParts() {
        val event = hourly()
        val parts = event.splitAt(split, json("""{"title": "Sync"}"""), "u2")
        assertEquals(
            json("""{"frequency": "weekly", "byHour": [9], "until": "2026-10-28T08:59:59"}"""),
            event.ruleAfter(parts.patch),
        )
        assertEquals(json("""{"frequency": "weekly", "byHour": [9]}"""), parts.following?.json?.get("recurrenceRule"))
    }

    @Test
    fun anEarlierEndStays() {
        val event = hourly(""", "until": "2026-10-20T09:00:00"""")
        val patch = checkNotNull(event.endedBefore(split))
        assertEquals("2026-10-20T09:00:00", event.applying(patch).json["recurrenceRule"].untilText())
    }

    @Test
    fun aCountThatCannotBeDividedRefusesTheSplit() {
        val counted = hourly(""", "count": 10""")
        assertFailsWith<IllegalArgumentException> { counted.endedBefore(split) }
        assertFailsWith<IllegalArgumentException> { counted.splitAt(split, json("{}"), "u2") }
    }

    @Test
    fun atTheFirstOccurrenceACountDoesNotMatter() {
        assertNull(hourly(""", "count": 10""").endedBefore(at("2026-10-14T09:00:00")))
    }

    @Test
    fun aRuleThatRepeatsWithinADayEndsToo() {
        val event =
            event(
                """
                {"start": "2026-10-14T09:00:00", "recurrenceRule": {"frequency": "hourly"},
                 "recurrenceOverrides": {"2026-10-14T11:00:00": {}}}
                """,
            )
        val patch = checkNotNull(event.endedBefore(at("2026-10-14T11:00:00")))
        assertEquals("2026-10-14T10:59:59", event.applying(patch).json["recurrenceRule"].untilText())
    }

    @Test
    fun anExcludedFirstEventDoesNotEmptyARuleThatRepeatsWithinADay() {
        val event =
            event(
                """
                {"start": "2026-10-14T09:00:00", "recurrenceRule": {"frequency": "hourly"},
                 "recurrenceOverrides": {"2026-10-14T09:00:00": {"excluded": true}, "2026-10-14T11:00:00": {}}}
                """,
            )
        val patch = checkNotNull(event.endedBefore(at("2026-10-14T11:00:00")))
        assertEquals("2026-10-14T10:59:59", event.applying(patch).json["recurrenceRule"].untilText())
    }

    private fun JsonElement?.untilText() = (this as? JsonObject)?.text("until")
}
