package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.DayOfWeek.FRIDAY
import kotlinx.datetime.DayOfWeek.MONDAY
import kotlinx.datetime.DayOfWeek.SUNDAY
import kotlinx.datetime.DayOfWeek.WEDNESDAY
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RecurrenceRuleJsonTest {
    private fun read(text: String) = RecurrenceRule.fromJson(json(text))

    @Test
    fun readsEveryPartItExpands() {
        val rule =
            read(
                """
                {"@type": "RecurrenceRule", "frequency": "yearly", "interval": 2, "rscale": "Gregorian",
                 "skip": "forward", "firstDayOfWeek": "su", "byDay": [{"@type": "NDay", "day": "fr", "nthOfPeriod": -1}],
                 "byMonthDay": [1, -1], "byMonth": ["3", "10"], "byYearDay": [100], "bySetPosition": [1], "count": 4}
                """,
            )
        assertEquals(
            RecurrenceRule(
                Frequency.Yearly,
                interval = 2,
                skip = Skip.Forward,
                firstDayOfWeek = SUNDAY,
                byDay = listOf(NDay(FRIDAY, -1)),
                byMonthDay = listOf(1, -1),
                byMonth = listOf(3, 10),
                byYearDay = listOf(100),
                bySetPosition = listOf(1),
                count = 4,
            ),
            rule,
        )
        assertEquals(rule, rule?.toJson()?.let { RecurrenceRule.fromJson(it) })
    }

    @Test
    fun writesOnlyWhatDiffersFromTheDefaults() {
        assertEquals(
            json("""{"@type": "RecurrenceRule", "frequency": "daily"}"""),
            RecurrenceRule(Frequency.Daily).toJson(),
        )
        val until = RecurrenceRule(Frequency.Weekly, byDay = days(MONDAY), until = at("2027-03-03T09:00:00"))
        assertEquals(
            json(
                """
                {"@type": "RecurrenceRule", "frequency": "weekly", "byDay": [{"@type": "NDay", "day": "mo"}],
                 "until": "2027-03-03T09:00:00"}
                """,
            ),
            until.toJson(),
        )
    }

    @Test
    fun aRuleWithSomethingElseDoesNotRead() {
        val unreadable =
            listOf(
                """"byHour": [9]""",
                """"byMinute": [0]""",
                """"example.com:x": 1""",
                """"rscale": "chinese"""",
                """"byMonth": ["5L"]""",
                """"byMonth": []""",
                """"byMonthDay": []""",
                """"bySetPosition": []""",
                """"skip": "sideways"""",
                """"interval": 0""",
                """"interval": "2"""",
                """"count": 0""",
                """"count": 2, "until": "2027-01-01T00:00:00"""",
                """"until": "next year"""",
                """"byDay": [{"day": "xx"}]""",
                """"byDay": [{"day": "mo", "nthOfPeriod": 2}]""",
                """"byMonthDay": [32]""",
                """"byMonthDay": [0]""",
                """"byWeekNo": [1]""",
            )
        unreadable.forEach { assertNull(read("""{"frequency": "daily", $it}"""), it) }
        assertNull(read("""{"frequency": "fortnightly"}"""))
        assertNull(read("""{}"""))
        assertNull(read("""{"frequency": "weekly", "byMonthDay": [1]}"""))
        assertNull(read("""{"frequency": "monthly", "byYearDay": [1]}"""))
    }

    @Test
    fun aPlainRuleIsOneTheFormCanMake() {
        val wednesday = at("2026-10-14T09:00:00")
        val plain =
            listOf(
                RecurrenceRule(Frequency.Daily),
                RecurrenceRule(Frequency.Weekly),
                RecurrenceRule(Frequency.Weekly, byDay = days(MONDAY, WEDNESDAY), firstDayOfWeek = SUNDAY),
                RecurrenceRule(Frequency.Monthly),
                RecurrenceRule(Frequency.Monthly, byMonthDay = listOf(14), skip = Skip.Backward),
                RecurrenceRule(Frequency.Yearly, byMonth = listOf(10), byMonthDay = listOf(14)),
            )
        plain.forEach { assertTrue(it.isPlain(wednesday), "$it") }
    }

    @Test
    fun aRuleTheFormCannotMakeIsNotPlain() {
        val wednesday = at("2026-10-14T09:00:00")
        val own =
            listOf(
                RecurrenceRule(Frequency.Daily, interval = 2),
                RecurrenceRule(Frequency.Daily, count = 3),
                RecurrenceRule(Frequency.Daily, until = at("2027-01-01T00:00:00")),
                RecurrenceRule(Frequency.Daily, byDay = days(MONDAY)),
                RecurrenceRule(Frequency.Weekly, byDay = days(MONDAY)),
                RecurrenceRule(Frequency.Monthly, byMonthDay = listOf(1)),
                RecurrenceRule(Frequency.Monthly, byDay = listOf(NDay(WEDNESDAY, 2))),
                RecurrenceRule(Frequency.Yearly, byMonth = listOf(3)),
                RecurrenceRule(Frequency.Hourly),
            )
        own.forEach { assertFalse(it.isPlain(wednesday), "$it") }
        val monthEnd = at("2026-10-31T09:00:00")
        assertFalse(RecurrenceRule(Frequency.Monthly, skip = Skip.Backward).isPlain(monthEnd))
        assertTrue(RecurrenceRule(Frequency.Monthly).isPlain(monthEnd))
        val leapDay = at("2028-02-29T09:00:00")
        assertFalse(RecurrenceRule(Frequency.Yearly, skip = Skip.Forward).isPlain(leapDay))
    }
}
