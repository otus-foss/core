package com.otusfoss.core.designsystem.calendar.schedule.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.otusfoss.core.dateformat.DateFormatter
import com.otusfoss.core.designsystem.calendar.events.components.EventRow
import com.otusfoss.core.designsystem.calendar.month.components.WeekStrip
import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.calendar.month.elements.DateEvent
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.resources.symbol_calendar_month
import com.otusfoss.core.designsystem.resources.symbol_calendar_today
import com.otusfoss.core.designsystem.resources.symbol_view_3_days
import com.otusfoss.core.designsystem.resources.symbol_view_agenda
import com.otusfoss.core.designsystem.shared.actionbar.components.ActionBar
import com.otusfoss.core.designsystem.shared.actionbar.components.BarAction
import com.otusfoss.core.designsystem.shared.actionbar.components.BarTabs
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.settings.components.PhoneExpansion
import com.otusfoss.core.designsystem.shared.settings.components.growingRows
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate

/**
 * The Schedule a theme preview's phone shows: the week, a day's events, of which [expansion] shows
 * more as the phone grows, and the action bar with its views. They are the real parts, drawn small,
 * over made-up events. Like any part of a page they take the app's theme, not the phone's palette,
 * so they cannot show colors that are only being tried.
 */
@Composable
public fun ColumnScope.SchedulePhoneScreen(expansion: PhoneExpansion) {
    val density = LocalDensity.current
    val small = Density(density.density * ThemeTokens.previewScale, density.fontScale)
    CompositionLocalProvider(LocalDensity provides small) {
        val formatter = remember { DateFormatter() }
        WeekStrip(sampleDates(formatter), onSelect = {})
        Box(Modifier.growingRows(expansion, shown = SHRUNK_ROWS, total = sampleEvents.size)) {
            Column {
                sampleEvents.forEach { event ->
                    EventRow(
                        event.title,
                        event.start,
                        event.calendar.name,
                        event.calendar.color,
                        onClick = {},
                        end = event.end,
                        place = event.place,
                    )
                }
            }
        }
        SampleBar()
    }
}

@Composable
private fun SampleBar() {
    val views =
        listOf(
            UiAction("Agenda", Res.drawable.symbol_view_agenda) {},
            UiAction("Day", Res.drawable.symbol_calendar_today) {},
            UiAction("3 days", Res.drawable.symbol_view_3_days) {},
            UiAction("Month", Res.drawable.symbol_calendar_month) {},
        )
    ActionBar(BarAction(UiAction("New event", Res.drawable.symbol_add) {}), tabs = BarTabs(views, selected = 0))
}

private const val SHRUNK_ROWS = 3

private class SampleCalendar(
    val name: String,
    val color: FolderColor,
)

private class SampleEvent(
    val title: String,
    val start: String,
    val end: String,
    val calendar: SampleCalendar,
    val place: String? = null,
)

private val personal = SampleCalendar("Personal", FolderColor.Orange)
private val work = SampleCalendar("Work", FolderColor.Blue)
private val gallery = SampleCalendar("Gallery", FolderColor.Teal)

/** The day of the Schedule's design, Wednesday, 14 October 2026. */
private val sampleEvents =
    listOf(
        SampleEvent("Coffee with Eli", "08:30", "09:00", personal, "Café Lumen"),
        SampleEvent("Studio standup", "09:30", "10:15", work, "Studio 3"),
        SampleEvent("Exhibition walkthrough", "11:00", "12:00", gallery, "West Gallery, Room 2"),
        SampleEvent("Client call", "11:15", "11:55", work),
        SampleEvent("Lunch with Nina", "12:30", "13:30", personal, "Bar Centrale"),
        SampleEvent("Poster design review", "14:00", "15:30", work, "Studio 3"),
        SampleEvent("Call with the print shop", "16:00", "16:45", work),
    )

private fun SampleCalendar.eventOn(day: LocalDate) = DateEvent("$name $day", name, name, color, day..day)

private fun sampleDates(formatter: DateFormatter): CalendarDates {
    val today = LocalDate.parse("2026-10-14")
    val events =
        listOf(
            "2026-10-12" to listOf(work, gallery),
            "2026-10-13" to listOf(work),
            "2026-10-14" to listOf(personal, work, gallery),
            "2026-10-15" to listOf(gallery, work),
            "2026-10-16" to listOf(work),
            "2026-10-18" to listOf(personal),
        ).flatMap { (day, calendars) -> calendars.map { it.eventOn(LocalDate.parse(day)) } }
    return CalendarDates(today, today..today, DayOfWeek.MONDAY, formatter, events)
}
