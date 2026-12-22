package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EndedBeforeTest {
    private val second = at("2026-10-21T09:00:00")
    private val weekly = RecurrenceRule(Frequency.Weekly)

    // Wednesdays at 9:00 from 14 October 2026.
    private fun standup(
        rule: RecurrenceRule? = weekly,
        more: String = "{}",
    ) = series("2026-10-14T09:00:00", rule, more)

    private fun CalendarEvent.endedAt(id: String): CalendarEvent = applying(checkNotNull(endedBefore(at(id))))

    private fun CalendarEvent.all() = dates("2026-01-01", "2027-12-31")

    @Test
    fun theRuleEndsWithTheLastOccurrenceBefore() {
        val ended = standup().endedAt("2026-10-28T09:00:00")
        assertEquals(at("2026-10-21T09:00:00"), ended.recurrence?.until)
        assertEquals(listOf("2026-10-14", "2026-10-21"), ended.all())
    }

    @Test
    fun aCountBecomesAnEnd() {
        val ended = standup(weekly.copy(count = 10)).endedAt("2026-10-28T09:00:00")
        assertEquals(weekly.copy(until = second), ended.recurrence)
    }

    @Test
    fun anEarlierEndStaysTheSameSeries() {
        val event = standup(weekly.copy(until = second), """{"recurrenceOverrides": {"2026-11-20T09:00:00": {}}}""")
        val ended = event.endedAt("2026-11-20T09:00:00")
        assertEquals(weekly.copy(until = second), ended.recurrence)
        assertEquals(listOf("2026-10-14", "2026-10-21"), ended.all())
    }

    @Test
    fun laterOverridesGoAndEarlierOnesStay() {
        val overrides =
            """
            {"recurrenceOverrides": {"2026-10-21T09:00:00": {"start": "2026-11-30T09:00:00"},
             "2026-10-28T09:00:00": {"title": "Retro"}, "2026-11-04T09:00:00": {"start": "2026-10-15T09:00:00"}}}
            """
        val ended = standup(more = overrides).endedAt("2026-10-28T09:00:00")
        // The second occurrence moved past the split still belongs to the part before it.
        assertEquals(listOf("2026-10-14", "2026-11-30"), ended.all())
        assertEquals(listOf("2026-10-21T09:00:00"), (ended.json["recurrenceOverrides"] as Map<*, *>).keys.toList())
    }

    @Test
    fun addedDatesWithoutChangesGoFromTheSplitOn() {
        val added = """{"2026-10-15T09:00:00": {}, "2026-10-29T09:00:00": {}, "2026-11-05T09:00:00": {}}"""
        val ended = standup(more = """{"recurrenceOverrides": $added}""").endedAt("2026-10-28T09:00:00")
        assertEquals(listOf("2026-10-14", "2026-10-15", "2026-10-21"), ended.all())
    }

    @Test
    fun theLastOverrideLeavesByItsOwnKey() {
        val event = standup(more = """{"recurrenceOverrides": {"2026-10-28T09:00:00": {"title": "Retro"}}}""")
        val ended = event.endedAt("2026-10-28T09:00:00")
        assertEquals(emptySet(), ended.overrideKeys())
    }

    @Test
    fun endingAtTheFirstOccurrenceLeavesNothing() = assertNull(standup().endedBefore(at("2026-10-14T09:00:00")))

    @Test
    fun endingAfterOnlyExcludedOccurrencesLeavesNothingToo() {
        val event = standup(more = """{"recurrenceOverrides": {"2026-10-14T09:00:00": {"excluded": true}}}""")
        assertNull(event.endedBefore(second))
        assertEquals(listOf("2026-10-21"), event.endedAt("2026-10-28T09:00:00").all())
    }

    @Test
    fun anAddedDateBeforeTheStartOutlivesTheRule() {
        val event = standup(more = """{"recurrenceOverrides": {"2026-10-07T09:00:00": {}}}""")
        val ended = event.endedAt("2026-10-14T09:00:00")
        assertNull(ended.recurrence)
        assertEquals(listOf("2026-10-07"), ended.all())
    }

    @Test
    fun aMonthlySeriesEndsOnADateSkipMoved() {
        val rule = RecurrenceRule(Frequency.Monthly, skip = Skip.Backward)
        val ended = series("2026-01-31T09:00:00", rule).endedAt("2026-03-31T09:00:00")
        assertEquals(listOf("2026-01-31", "2026-02-28"), ended.all())
    }

    @Test
    fun aWholeDaySeriesEndsBeforeADay() {
        val event =
            series("2026-10-14T00:00:00", RecurrenceRule(Frequency.Daily), """{"showWithoutTime": true}""")
        assertEquals(listOf("2026-10-14", "2026-10-15"), event.endedAt("2026-10-16T00:00:00").all())
    }

    @Test
    fun aRuleThatDoesNotReadKeepsItsPartsAndEndsBeforeTheSplit() {
        val event =
            event(
                """
                {"start": "2026-10-14T09:00:00", "recurrenceRule": {"frequency": "daily", "byHour": [9]},
                 "recurrenceOverrides": {"2026-10-20T09:00:00": {}}}
                """,
            )
        val patch = event.endedBefore(at("2026-10-20T09:00:00"))
        assertEquals(
            json(
                """
                {"recurrenceRule": {"frequency": "daily", "byHour": [9], "until": "2026-10-20T08:59:59"},
                 "recurrenceOverrides": null}
                """,
            ),
            patch,
        )
    }
}
