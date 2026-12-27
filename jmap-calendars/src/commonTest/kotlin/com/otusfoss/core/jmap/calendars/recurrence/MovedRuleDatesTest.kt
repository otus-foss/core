package com.otusfoss.core.jmap.calendars.recurrence

import com.otusfoss.core.jmap.calendars.CalendarEvent
import kotlinx.datetime.DayOfWeek.FRIDAY
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.THURSDAY
import kotlinx.datetime.DayOfWeek.TUESDAY
import kotlinx.datetime.DayOfWeek.WEDNESDAY
import kotlin.test.Test
import kotlin.test.assertEquals

/** Monthly and yearly rules, whose dates do not all move by the same number of days. */
class MovedRuleDatesTest {
    private val secondTuesday = RecurrenceRule(Frequency.Monthly, byDay = listOf(NDay(TUESDAY, 2)))
    private val marked =
        """
        {"recurrenceOverrides": {"2026-09-08T09:00:00": {"excluded": true},
         "2026-12-08T09:00:00": {"title": "Party"}}}
        """

    // From 13 January 2026, moved to Thursday 15 January: the third Thursday.
    private fun CalendarEvent.onThursdays() =
        allOccurrences("2026-01-13T09:00:00", """{"start": "2026-01-15T09:00:00"}""")

    @Test
    fun exclusionsAndChangesStayInTheirMonth() {
        val moved = series("2026-01-13T09:00:00", secondTuesday, marked).onThursdays()
        assertEquals(listOf(NDay(THURSDAY, 3)), moved.recurrence?.byDay)
        assertEquals(setOf("2026-09-17T09:00:00", "2026-12-17T09:00:00"), moved.overrideKeys())
        assertEquals(listOf("2026-08-20", "2026-10-15"), moved.dates("2026-08-01", "2026-10-31"))
        assertEquals(listOf("2026-12-17T09:00 Party"), moved.titled("2026-12-01", "2026-12-31"))
    }

    @Test
    fun anEndMovesToTheLastDateOfTheMovedRule() {
        val event = series("2026-01-13T09:00:00", secondTuesday.copy(until = at("2026-09-08T09:00:00")))
        val moved = event.onThursdays()
        assertEquals(at("2026-09-17T09:00:00"), moved.recurrence?.until)
        assertEquals(9, moved.dates("2026-01-01", "2027-12-31").size)
    }

    // What "delete this and future events" wrote can be moved again without losing its last event.
    @Test
    fun theOldPartOfASplitKeepsEveryOccurrenceWhenMoved() {
        val event = series("2026-01-13T09:00:00", secondTuesday)
        val ended = event.applying(checkNotNull(event.endedBefore(at("2026-10-13T09:00:00"))))
        assertEquals(9, ended.onThursdays().dates("2026-01-01", "2027-12-31").size)
    }

    @Test
    fun aMonthThatLosesItsDateLosesItsOverrideToo() {
        val rule = RecurrenceRule(Frequency.Monthly, byMonthDay = listOf(28), until = at("2026-06-28T09:00:00"))
        val june = """{"recurrenceOverrides": {"2026-06-28T09:00:00": {"title": "June"}}}"""
        val event = series("2026-01-28T09:00:00", rule, june)
        val moved = event.allOccurrences("2026-01-28T09:00:00", """{"start": "2026-01-31T09:00:00"}""")
        assertEquals(emptySet(), moved.overrideKeys())
        assertEquals(listOf("2026-01-31", "2026-03-31", "2026-05-31"), moved.dates("2026-01-01", "2027-12-31"))
    }

    // 31 January and 31 March. A day later, the rule on the 1st also gives 1 March.
    @Test
    fun aCountThatWouldRunOutBeforeTheMovedDateBecomesAnEnd() {
        val event = series("2026-01-31T09:00:00", RecurrenceRule(Frequency.Monthly, count = 2))
        val moved = event.allOccurrences("2026-03-31T09:00:00", """{"start": "2026-04-01T09:00:00"}""")
        assertEquals(null to at("2026-04-01T09:00:00"), moved.recurrence?.count to moved.recurrence?.until)
        assertEquals(listOf("2026-02-01", "2026-03-01", "2026-04-01"), moved.dates("2026-01-01", "2027-12-31"))
    }

    @Test
    fun aLongerCountStillReachesItsLastMovedDate() {
        val event = series("2026-01-31T09:00:00", RecurrenceRule(Frequency.Monthly, count = 6))
        val moved = event.allOccurrences("2026-03-31T09:00:00", """{"start": "2026-04-01T09:00:00"}""")
        val dates = moved.dates("2026-01-01", "2027-12-31")
        assertEquals("2026-02-01" to "2026-11-01", dates.first() to dates.last())
        assertEquals(10, dates.size)
    }

    @Test
    fun aCountOfLeapDaysReachesItsLastMovedDate() {
        val event = series("2028-02-29T09:00:00", RecurrenceRule(Frequency.Yearly, count = 2))
        val moved = event.allOccurrences("2032-02-29T09:00:00", """{"start": "2032-03-01T09:00:00"}""")
        assertEquals(
            listOf("2028-03-01", "2029-03-01", "2030-03-01", "2031-03-01", "2032-03-01"),
            moved.dates("2028-01-01", "2040-12-31"),
        )
    }

    @Test
    fun aCountStaysWhileTheMovedRuleGivesAsManyDates() {
        val event = series("2026-01-13T09:00:00", secondTuesday.copy(count = 3))
        assertEquals(3, event.onThursdays().recurrence?.count)
    }

    @Test
    fun theEditedOccurrenceLandsWhereItWasMoved() {
        val event = series("2026-01-13T09:00:00", secondTuesday)
        val moved = event.allOccurrences("2026-03-10T09:00:00", """{"start": "2026-03-12T09:00:00"}""")
        assertEquals(listOf(NDay(THURSDAY, 2)), moved.recurrence?.byDay)
        assertEquals(listOf("2026-01-08", "2026-02-12", "2026-03-12"), moved.dates("2026-01-01", "2026-03-31"))
    }

    @Test
    fun aMoveIntoTheNextMonthTakesEveryOccurrenceAlong() {
        val rule = RecurrenceRule(Frequency.Monthly, byMonthDay = listOf(28))
        val retro = """{"recurrenceOverrides": {"2026-05-28T09:00:00": {"title": "Retro"}}}"""
        val event = series("2026-01-28T09:00:00", rule, retro)
        val moved = event.allOccurrences("2026-03-28T09:00:00", """{"start": "2026-04-04T09:00:00"}""")
        assertEquals(listOf("2026-02-04", "2026-03-04", "2026-04-04"), moved.dates("2026-01-01", "2026-04-30"))
        assertEquals(listOf("2026-06-04T09:00 Retro"), moved.titled("2026-06-01", "2026-06-30"))
    }

    @Test
    fun aSeriesSplitOnADateSkipMovedCanStillChangeItsDay() {
        val rule = RecurrenceRule(Frequency.Monthly, skip = Skip.Backward)
        val event = series("2026-01-31T09:00:00", rule)
        val changes = """{"start": "2026-03-30T09:00:00"}"""
        val unsplit = event.allOccurrences("2026-03-31T09:00:00", changes)
        val split = event.splitAt(at("2026-02-28T09:00:00"), json("{}"), "u2")
        val following = checkNotNull(split.following).allOccurrences("2026-03-31T09:00:00", changes)
        val expected = listOf("2026-02-28", "2026-03-30", "2026-04-30", "2026-05-30")
        assertEquals(expected, following.dates("2026-02-01", "2026-05-31"))
        assertEquals(expected, unsplit.dates("2026-02-01", "2026-05-31"))
    }

    // The last weekday of every second month, which cannot move as a rule.
    @Test
    fun aFixedDateMovedIntoTheNextMonthLeavesTheLaterMonths() {
        val weekdays = days(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY)
        val rule = RecurrenceRule(Frequency.Monthly, interval = 2, byDay = weekdays, bySetPosition = listOf(-1))
        val event = series("2026-07-31T09:00:00", rule.copy(until = at("2027-01-29T09:00:00")))

        val split = event.splitAt(at("2026-09-30T09:00:00"), json("""{"start": "2026-10-01T09:00:00"}"""), "u2")

        assertEquals(
            listOf("2026-10-01", "2026-11-30", "2027-01-29"),
            checkNotNull(split.following).dates("2026-08-01", "2027-03-31"),
        )
    }

    // February, April, and June have no 31st, and their dates skip into months the interval passes over.
    @Test
    fun theDatesBeforeTheFirstThatKeepsTheIntervalStayAsAddedDates() {
        val rule = RecurrenceRule(Frequency.Monthly, interval = 2, skip = Skip.Forward)
        val moved = listOf("2026-03-01", "2026-05-01", "2026-07-01", "2026-08-31")

        listOf(rule.copy(until = at("2026-08-28T09:00:00")), rule.copy(count = 4)).forEach {
            val event = series("2026-02-28T09:00:00", it)
            val later = event.allOccurrences("2026-08-28T09:00:00", """{"start": "2026-08-31T09:00:00"}""")

            assertEquals(moved, later.dates("2026-01-01", "2027-12-31"))
        }
    }

    // -5 is in few months, and the meeting of a month without it would be lost.
    @Test
    fun theLastMondayMovedIntoTheNextMonthBecomesTheFirstOne() {
        val review = """{"recurrenceOverrides": {"2026-12-28T09:00:00": {"title": "Year review"}}}"""
        val rule = RecurrenceRule(Frequency.Monthly, byDay = listOf(NDay(MONDAY, -1)))
        val event = series("2026-11-30T09:00:00", rule, review)
        val moved = event.allOccurrences("2026-11-30T09:00:00", """{"start": "2026-12-01T09:00:00"}""")
        assertEquals(listOf(NDay(TUESDAY, 1)), moved.recurrence?.byDay)
        assertEquals(listOf("2027-01-05T09:00 Year review"), moved.titled("2027-01-01", "2027-01-31"))
    }

    @Test
    fun theLastDayMovedIntoTheNextMonthBecomesTheFirstOne() {
        val event = series("2026-01-31T09:00:00", RecurrenceRule(Frequency.Monthly, byMonthDay = listOf(-1)))
        val moved = event.allOccurrences("2026-02-28T09:00:00", """{"start": "2026-03-01T09:00:00"}""")
        assertEquals(listOf(1), moved.recurrence?.byMonthDay)
        assertEquals(listOf("2026-02-01", "2026-03-01", "2026-04-01"), moved.dates("2026-01-01", "2026-04-30"))
    }
}
