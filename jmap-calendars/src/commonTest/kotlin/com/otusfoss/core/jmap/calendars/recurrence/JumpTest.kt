package com.otusfoss.core.jmap.calendars.recurrence

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.atTime
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals

class JumpTest {
    // Walking from the start is the plain reading of a rule, so a jump has to agree with it.
    @Test
    fun jumpingToARangeFindsWhatWalkingThereFinds() {
        val random = Random(SEED)
        repeat(CASES) {
            val rule = random.rule()
            val start = LocalDate(2020, 1, 1).plusDays(random.nextInt(1500)).atTime(9, 0)
            val from = start.date.plusDays(random.nextInt(-100, 2500))
            val to = from.plusDays(random.nextInt(80))
            val expansion = RuleExpansion(rule, start)
            val walked = expansion.between(start.date, to).filter { it.date >= from }.toList()
            assertEquals(walked, expansion.between(from, to).toList(), "$rule from $start, $from to $to")
        }
    }

    private fun Random.rule(): RecurrenceRule {
        val frequency = listOf(Frequency.Daily, Frequency.Weekly, Frequency.Monthly, Frequency.Yearly).random(this)
        val monthDays = if (frequency == Frequency.Weekly) emptyList() else some(listOf(1, 15, 29, 30, 31, -1, -31))
        val weekdays = some(DayOfWeek.entries).map { NDay(it) }
        return RecurrenceRule(
            frequency,
            interval = nextInt(1, 6),
            byDay = weekdays,
            byMonthDay = monthDays,
            byMonth = some(listOf(2, 4, 7, 12)),
            bySetPosition = if (weekdays.isEmpty()) emptyList() else some(listOf(1, 2, -1)),
            count = nextInt(1, 300).takeIf { nextBoolean() },
            firstDayOfWeek = DayOfWeek.entries.random(this),
            skip = Skip.entries.random(this),
        )
    }

    // Most rules leave a part out.
    private fun <T> Random.some(values: List<T>): List<T> =
        if (nextInt(3) == 0) values.filter { nextInt(3) == 0 } else emptyList()
}

private const val SEED = 7529
private const val CASES = 3000
