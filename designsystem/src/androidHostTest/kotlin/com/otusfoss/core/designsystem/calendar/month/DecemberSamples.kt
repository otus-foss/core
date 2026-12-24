package com.otusfoss.core.designsystem.calendar.month

import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.calendar.month.elements.DateEvent
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import kotlinx.datetime.LocalDate

/** The calendars of December's made-up events. */
private val personal = FolderColor.Red
private val work = FolderColor.Blue
private val family = FolderColor.Green

/** A December with time off over Christmas, trips, meetings, an invitation, and a declined call. */
internal val decemberEvents: List<DateEvent> =
    listOf(
        event("PTO", personal, 21..32, joined = true),
        event("Offsite in Basel", work, 10..11, joined = true),
        event("Mila visits", family, 4..7, joined = true),
        event("Ski weekend", personal, 5..6, joined = true),
        event("Ski weekend with the Webers", family, 28..30, joined = true).copy(proposed = true),
        event("Design review", work, 2..2),
        event("Team lunch", work, 3..3),
        event("Pick up skis", personal, 4..4),
        event("Dentist", personal, 8..8),
        event("Design review", work, 9..9),
        event("Jazz at the Moods", personal, 12..12),
        event("Quarterly planning", work, 15..15).copy(proposed = true),
        event("Vendor call", work, 17..17).copy(declined = true),
        event("Secret Santa", work, 17..17),
        event("Christmas market", family, 19..19),
        event("Christmas lunch", family, 25..25),
        event("Dinner at Nina's", family, 31..31),
    )

/** The same, and a day with more than its place in the open month holds. */
internal val busyDecember: List<DateEvent> =
    decemberEvents +
        listOf("Studio standup", "Design review", "Budget call", "1:1 with Eli", "Print proofs", "Release notes")
            .map { event(it, work, 16..16) } +
        listOf("Physio", "Groceries").map { event(it, personal, 16..16) } +
        listOf("Parents' evening").map { event(it, family, 16..16) } +
        event("Vendor call", work, 23..23).copy(declined = true) +
        listOf("Wrap gifts", "Tree", "Bakery", "Post office", "Carols").map { event(it, family, 23..23) }

internal val DECEMBER_24 = LocalDate(2026, 12, 24)

internal fun decemberDates(events: List<DateEvent> = decemberEvents): CalendarDates =
    sampleDates(DECEMBER_24..DECEMBER_24, events = events).copy(today = DECEMBER_24)

/** An event over [days] of December, which go on into January. */
internal fun event(
    title: String,
    calendar: FolderColor,
    days: IntRange,
    joined: Boolean = false,
): DateEvent =
    DateEvent("$title $days", title, calendar.name, calendar, december(days.first)..december(days.last), joined)

private fun december(day: Int) = LocalDate.fromEpochDays(LocalDate(2026, 12, 1).toEpochDays() + day - 1)
