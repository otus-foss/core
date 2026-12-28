package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlinx.datetime.DayOfWeek.FRIDAY
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.THURSDAY
import kotlinx.datetime.DayOfWeek.TUESDAY
import kotlinx.datetime.DayOfWeek.WEDNESDAY
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SplitAtTest {
    private val third = at("2026-10-28T09:00:00")
    private val weekly = RecurrenceRule(Frequency.Weekly)

    // Wednesdays at 9:00 from 14 October 2026.
    private fun standup(
        rule: RecurrenceRule = weekly,
        more: String = "{}",
    ) = series("2026-10-14T09:00:00", rule, more)

    private class Parts(
        val old: CalendarEvent,
        val new: CalendarEvent,
    )

    private fun CalendarEvent.split(
        id: String = "2026-10-28T09:00:00",
        changes: String = "{}",
    ): Parts {
        val split = splitAt(at(id), json(changes), "u2")
        return Parts(applying(split.patch), checkNotNull(split.following))
    }

    private fun CalendarEvent.all(to: String = "2027-12-31") = dates("2026-01-01", to)

    private fun CalendarEvent.shown(to: String = "2026-11-18") =
        found("2026-10-01", to).map { "${it.start} ${it.event.title}" }

    @Test
    fun theOldSeriesEndsAndTheNewOneGoesOn() {
        val parts = standup().split()
        assertEquals(listOf("2026-10-14", "2026-10-21"), parts.old.all())
        assertEquals(listOf("2026-10-28", "2026-11-04"), parts.new.all("2026-11-04"))
        assertEquals("u2", parts.new.uid)
        assertNull(parts.new.id)
    }

    @Test
    fun aCountIsDivided() {
        val parts = standup(weekly.copy(count = 5)).split()
        assertEquals(3, parts.new.recurrence?.count)
        assertEquals(standup(weekly.copy(count = 5)).all(), parts.old.all() + parts.new.all())
    }

    @Test
    fun anEndStaysWithTheNewSeries() {
        val parts = standup(weekly.copy(until = at("2026-11-11T09:00:00"))).split()
        assertEquals(at("2026-11-11T09:00:00"), parts.new.recurrence?.until)
        assertEquals(listOf("2026-10-28", "2026-11-04", "2026-11-11"), parts.new.all())
    }

    @Test
    fun theChangesApplyFromTheSplitOn() {
        val parts = standup().split(changes = """{"title": "Sync", "start": "2026-10-28T10:00:00"}""")
        assertEquals(listOf("2026-10-14T09:00 Standup", "2026-10-21T09:00 Standup"), parts.old.shown())
        assertEquals(
            listOf("2026-10-28T10:00 Sync", "2026-11-04T10:00 Sync"),
            parts.new.shown("2026-11-04"),
        )
    }

    @Test
    fun laterOverridesMoveOverAndFollowTheNewTime() {
        val overrides =
            """
            {"recurrenceOverrides": {"2026-10-21T09:00:00": {"title": "Early"},
             "2026-10-28T09:00:00": {"title": "Retro"}, "2026-11-04T09:00:00": {"excluded": true},
             "2026-11-11T09:00:00": {"title": "Late", "start": "2026-11-12T09:00:00"}}}
            """
        val parts = standup(more = overrides).split(changes = """{"start": "2026-10-28T10:00:00"}""")
        assertEquals(listOf("2026-10-14T09:00 Standup", "2026-10-21T09:00 Early"), parts.old.shown())
        assertEquals(
            listOf("2026-10-28T10:00 Retro", "2026-11-11T10:00 Late", "2026-11-18T10:00 Standup"),
            parts.new.shown(),
        )
    }

    @Test
    fun aNewDayTurnsTheRuleOfTheNewSeriesOnly() {
        val rule = weekly.copy(byDay = days(MONDAY, WEDNESDAY))
        val parts = standup(rule).split(changes = """{"start": "2026-10-29T09:00:00"}""")
        assertEquals(days(TUESDAY, THURSDAY), parts.new.recurrence?.byDay)
        assertEquals(listOf("2026-10-14", "2026-10-19", "2026-10-21", "2026-10-26"), parts.old.all())
        assertEquals(listOf("2026-10-29", "2026-11-03", "2026-11-05"), parts.new.all("2026-11-05"))
    }

    // The new start is the date the user sees, also when that occurrence had moved on its own.
    @Test
    fun aMovedOccurrenceSplitsAtItsNewDay() {
        val moved = """{"recurrenceOverrides": {"2026-10-28T09:00:00": {"start": "2026-10-29T15:00:00"}}}"""
        val parts = standup(more = moved).split(changes = """{"start": "2026-10-29T16:00:00"}""")
        assertEquals(listOf("2026-10-29", "2026-11-05"), parts.new.all("2026-11-05"))
        val kept = standup(more = moved).split(changes = """{"title": "Sync"}""")
        assertEquals(listOf("2026-10-29T15:00 Sync", "2026-11-04T09:00 Sync"), kept.new.shown("2026-11-04"))
    }

    @Test
    fun aRuleWhoseDaysCannotMoveStillPutsTheEditedOccurrenceWhereItWasMoved() {
        val secondWorkday =
            RecurrenceRule(
                Frequency.Monthly,
                byDay = days(MONDAY, TUESDAY, WEDNESDAY, THURSDAY),
                bySetPosition = listOf(2),
            )
        val event =
            series(
                "2026-10-05T09:00:00",
                secondWorkday,
                """{"recurrenceOverrides": {"2026-11-03T09:00:00": {"title": "Retro"}}}""",
            )
        val parts = event.split("2026-11-03T09:00:00", """{"start": "2026-11-02T09:00:00"}""")
        assertEquals(listOf("2026-11-02T09:00 Retro", "2026-12-02T09:00 Standup"), parts.new.shown("2026-12-31"))
    }

    @Test
    fun aDateThatAnEarlierStartReplacesDoesNotUseUpTheCount() {
        val lastWorkday =
            RecurrenceRule(
                Frequency.Monthly,
                byDay = days(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY),
                bySetPosition = listOf(-1),
                count = 6,
            )
        val event = series("2026-07-31T09:00:00", lastWorkday)
        val parts = event.split("2026-09-30T09:00:00", """{"start": "2026-09-29T09:00:00"}""")
        assertEquals(listOf("2026-07-31", "2026-08-31"), parts.old.all())
        assertEquals(listOf("2026-09-29", "2026-10-30", "2026-11-30", "2026-12-31"), parts.new.all())
    }

    @Test
    fun splittingAtTheFirstOccurrenceChangesTheWholeSeries() {
        val split = standup().splitAt(at("2026-10-14T09:00:00"), json("""{"title": "Sync"}"""), "u2")
        assertNull(split.following)
        assertEquals(json("""{"title": "Sync"}"""), split.patch)
    }

    @Test
    fun aStartThatSkipMovedDoesNotBecomeTheDayOfTheMonth() {
        val rule = RecurrenceRule(Frequency.Monthly, skip = Skip.Backward)
        val parts = series("2026-01-31T09:00:00", rule).split("2026-02-28T09:00:00")
        assertEquals(listOf("2026-01-31"), parts.old.all())
        assertEquals(listOf("2026-02-28", "2026-03-31", "2026-04-30"), parts.new.all("2026-04-30"))
    }

    @Test
    fun aDateThatSkipPushedIntoTheNextMonthKeepsTheStepOfTheInterval() {
        val rule = RecurrenceRule(Frequency.Monthly, interval = 2, skip = Skip.Forward, count = 5)
        val event = series("2026-12-31T09:00:00", rule)
        val expected = listOf("2026-12-31", "2027-03-01", "2027-05-01", "2027-07-01", "2027-08-31")
        assertEquals(expected, event.all())
        val parts = event.split("2027-03-01T09:00:00")
        assertEquals(expected, parts.old.all() + parts.new.all())
    }

    @Test
    fun aNewRuleOnAShiftedDateStartsThere() {
        val rule = RecurrenceRule(Frequency.Monthly, interval = 2, skip = Skip.Forward)
        val daily = RecurrenceRule(Frequency.Daily, count = 2)
        val changes = """{"recurrenceRule": ${daily.toJson()}}"""
        val parts = series("2026-12-31T09:00:00", rule).split("2027-03-01T09:00:00", changes)
        assertEquals(listOf("2027-03-01", "2027-03-02"), parts.new.all())
    }

    @Test
    fun aLeapDaySeriesSplitsInAPlainYear() {
        val rule = RecurrenceRule(Frequency.Yearly, skip = Skip.Forward)
        val event = series("2024-02-29T09:00:00", rule)
        val parts = event.split("2026-03-01T09:00:00")
        assertEquals(event.dates("2026-01-01", "2030-12-31"), parts.new.dates("2026-01-01", "2030-12-31"))
    }

    @Test
    fun aNewRuleStartsTheNewSeries() {
        val daily = RecurrenceRule(Frequency.Daily, count = 3)
        val parts = standup().split(changes = """{"recurrenceRule": ${daily.toJson()}}""")
        assertEquals(listOf("2026-10-28", "2026-10-29", "2026-10-30"), parts.new.all())
    }

    @Test
    fun endingTheRepeatingFromHereLeavesTheOccurrenceAlone() {
        val overrides = """{"recurrenceOverrides": {"2026-10-28T09:00:00": {"title": "Retro"}}}"""
        val parts = standup(more = overrides).split(changes = """{"recurrenceRule": null}""")
        assertNull(parts.new.json["recurrenceRule"])
        assertNull(parts.new.json["recurrenceOverrides"])
        assertNull(parts.new.recurrenceId)
        assertEquals(listOf("2026-10-28T09:00 Retro"), parts.new.shown("2027-01-01"))
    }

    @Test
    fun theTwoPartsNameEachOtherAndKeepNothingTheServerSet() {
        val event = standup(more = """{"created": "2026-01-01T00:00:00Z", "sequence": 3, "example.com:x": 1}""")
        val parts = event.split()
        assertEquals(json("""{"u2": {"@type": "Relation", "relation": {"next": true}}}"""), parts.old.json["relatedTo"])
        assertEquals(
            json("""{"u1": {"@type": "Relation", "relation": {"first": true}}}"""),
            parts.new.json["relatedTo"],
        )
        listOf("id", "created", "sequence").forEach { assertNull(parts.new.json[it], it) }
        assertEquals(event.json["example.com:x"], parts.new.json["example.com:x"])
    }

    @Test
    fun aSecondSplitStillNamesTheFirstSeries() {
        val once = standup().split("2026-10-21T09:00:00")
        val twice = once.new.splitAt(third, json("{}"), "u3")
        assertEquals(
            json("""{"u1": {"@type": "Relation", "relation": {"first": true}}}"""),
            twice.following?.json?.get("relatedTo"),
        )
        assertEquals(setOf("u1", "u3"), (once.new.applying(twice.patch).json["relatedTo"] as Map<*, *>).keys)
    }

    @Test
    fun endingTheRepeatingFromTheFirstDateLeftKeepsThatDate() {
        val overrides =
            """
            {"recurrenceOverrides": {"2026-10-14T09:00:00": {"excluded": true},
             "2026-10-21T09:00:00": {"title": "Retro", "start": "2026-10-22T15:00:00"}}}
            """
        val event = standup(more = overrides)
        val split = event.splitAt(at("2026-10-21T09:00:00"), json("""{"recurrenceRule": null}"""), "u2")
        val kept = event.applying(split.patch)
        assertNull(split.following)
        assertNull(kept.json["recurrenceOverrides"])
        assertNull(kept.recurrenceId)
        assertEquals(listOf("2026-10-22T15:00 Retro"), kept.shown("2027-01-01"))
    }
}
