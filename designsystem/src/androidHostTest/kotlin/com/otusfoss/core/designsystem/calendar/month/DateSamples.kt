package com.otusfoss.core.designsystem.calendar.month

import com.otusfoss.core.dateformat.DateFormatPreference
import com.otusfoss.core.dateformat.DateFormatter
import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.calendar.month.elements.DateEvent
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

/** The sample clock's day, a Wednesday. */
internal val TODAY = LocalDate(2026, 10, 14)
internal val OCTOBER = YearMonth(2026, 10)

private val orange = FolderColor.Orange
private val blue = FolderColor.Blue
private val teal = FolderColor.Teal

/** An event for each of the calendars, known by their colors, on a day. */
internal fun dots(calendars: Map<LocalDate, List<FolderColor>>): List<DateEvent> =
    calendars.flatMap { (day, colors) ->
        colors.map { DateEvent("$it $day", "$it time", it.name, it, day..day) }
    }

/** The calendars with events per day of October, as the design screens show them. */
private val octoberDots: Map<LocalDate, List<FolderColor>> =
    mapOf(
        1 to listOf(blue),
        2 to listOf(teal),
        5 to listOf(blue),
        6 to listOf(blue, teal),
        7 to listOf(blue),
        9 to listOf(teal, orange),
        12 to listOf(blue, teal),
        13 to listOf(blue),
        14 to listOf(orange, blue, teal),
        15 to listOf(teal, blue),
        16 to listOf(blue),
        18 to listOf(orange),
        19 to listOf(blue),
        21 to listOf(blue, teal),
        22 to listOf(blue),
        24 to listOf(orange),
        28 to listOf(blue, orange),
        30 to listOf(teal),
    ).mapKeys { LocalDate(2026, 10, it.key) }

internal fun sampleDates(
    selected: ClosedRange<LocalDate> = TODAY..TODAY,
    weekStart: DayOfWeek = DayOfWeek.MONDAY,
    events: List<DateEvent> = dots(octoberDots),
): CalendarDates =
    CalendarDates(
        today = TODAY,
        selected = selected,
        weekStart = weekStart,
        formatter = DateFormatter(DateFormatPreference.DayMonthYearDots, "en-GB"),
        events = events,
    )
