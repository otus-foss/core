package com.otusfoss.core.designsystem.calendar.month.elements

import com.otusfoss.core.designsystem.calendar.month.TODAY
import com.otusfoss.core.designsystem.calendar.month.sampleDates
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlin.test.Test
import kotlin.test.assertEquals

/** Which days a month's weeks hold, what a screen reader calls a day, and a moved selection. */
class CalendarDatesTest {
    private fun firstAndLast(
        month: YearMonth,
        weekStart: DayOfWeek = DayOfWeek.MONDAY,
    ) = monthWeeks(month, weekStart).let { it.first().first() to it.last().last() }

    @Test
    fun weeksReachIntoTheMonthsAround() {
        assertEquals(LocalDate(2026, 9, 28) to LocalDate(2026, 11, 1), firstAndLast(YearMonth(2026, 10)))
    }

    @Test
    fun weeksReachAcrossTheYearsEnd() {
        assertEquals(LocalDate(2026, 11, 30) to LocalDate(2027, 1, 3), firstAndLast(YearMonth(2026, 12)))
        assertEquals(LocalDate(2026, 12, 28) to LocalDate(2027, 1, 31), firstAndLast(YearMonth(2027, 1)))
    }

    @Test
    fun weeksStartOnTheGivenDay() {
        val october = YearMonth(2026, 10)
        assertEquals(LocalDate(2026, 9, 27), firstAndLast(october, DayOfWeek.SUNDAY).first)
        assertEquals(LocalDate(2026, 9, 26), firstAndLast(october, DayOfWeek.SATURDAY).first)
        DayOfWeek.entries.forEach { start ->
            monthWeeks(october, start).forEach { week ->
                assertEquals(start, week.first().dayOfWeek)
                assertEquals(7, week.size)
            }
        }
    }

    @Test
    fun aMonthTakesFourToSixWeeks() {
        assertEquals(4, monthWeeks(YearMonth(2027, 2), DayOfWeek.MONDAY).size)
        assertEquals(5, monthWeeks(YearMonth(2026, 10), DayOfWeek.MONDAY).size)
        assertEquals(6, monthWeeks(YearMonth(2026, 8), DayOfWeek.MONDAY).size)
    }

    @Test
    fun aMonthsPageShowsTheSelectedWeekWheneverItsWeeksHoldIt() {
        val october = YearMonth(2026, 10)

        fun focus(day: LocalDate) = pageOf(october, day..day, DayOfWeek.MONDAY).focus
        assertEquals(LocalDate(2026, 11, 1), focus(LocalDate(2026, 11, 1)))
        assertEquals(LocalDate(2026, 9, 28), focus(LocalDate(2026, 9, 28)))
        assertEquals(LocalDate(2026, 10, 1), focus(LocalDate(2026, 11, 2)))
    }

    @Test
    fun aDayIsNamedWithWhatMarksIt() {
        val dates = sampleDates()
        assertEquals("Wednesday, 14 October, today, 3 calendars with events", dates.spoken(TODAY))
        assertEquals("Thursday, 1 October, 1 calendar with events", dates.spoken(LocalDate(2026, 10, 1)))
        assertEquals("Thursday, 8 October", dates.spoken(LocalDate(2026, 10, 8)))
    }

    @Test
    fun moreThanThreeCalendarsKeepTheirNumberInTheName() {
        val four = listOf(FolderColor.Red, FolderColor.Green, FolderColor.Pink, FolderColor.Teal)
        val dates = sampleDates(dots = mapOf(TODAY to four))
        assertEquals("Wednesday, 14 October, today, 4 calendars with events", dates.spoken(TODAY))
    }

    @Test
    fun aMovedSelectionStaysAsLongAcrossAWeeksEnd() {
        val three = sampleDates(TODAY..LocalDate(2026, 10, 16))
        assertEquals(LocalDate(2026, 10, 31)..LocalDate(2026, 11, 2), three.selectionFrom(LocalDate(2026, 10, 31)))
    }
}
