package com.otusfoss.core.designsystem.calendar.month

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.calendar.month.components.DateRoom
import com.otusfoss.core.designsystem.calendar.month.components.DateRoomState
import com.otusfoss.core.designsystem.calendar.month.components.DateStop
import com.otusfoss.core.designsystem.calendar.month.components.MonthPill
import com.otusfoss.core.designsystem.calendar.month.components.rememberDateRoomState
import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_search
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.panels.components.ChipPlacement
import com.otusfoss.core.designsystem.shared.panels.components.ContextPanel
import com.otusfoss.core.designsystem.shared.panels.components.PanelMotion
import com.otusfoss.core.designsystem.shared.panels.elements.PanelNavigation
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth

/** What a schedule keeps: the selection and the shown month, which a test reads and drives. */
internal class ScheduleDays(
    dates: CalendarDates,
    month: YearMonth = dates.selected.start.yearMonth,
) {
    var dates by mutableStateOf(dates)
    var month by mutableStateOf(month)
    lateinit var room: DateRoomState

    /** Where the room rests: on the month for a page that always shows it. */
    var restsAt by mutableStateOf(DateStop.Week)

    val selected: ClosedRange<LocalDate> get() = dates.selected

    fun select(days: ClosedRange<LocalDate>) {
        dates = dates.copy(selected = days)
    }
}

/** A page with the control panel and its room of days, wired as the schedule screen wires it. */
@Composable
internal fun SchedulePage(
    days: ScheduleDays,
    modifier: Modifier = Modifier,
    onNavigate: () -> Unit = {},
) {
    val room = rememberDateRoomState(days.month, days.dates.weekStart, restsAt = days.restsAt)
    LaunchedEffect(days.restsAt) { room.expansion.collapse() }
    days.room = room
    Box(modifier.fillMaxSize().background(OtusColors.bgRegular)) {
        ContextPanel(
            navigation = { PanelNavigation("Open navigation", onNavigate) },
            placement = ChipPlacement.None,
            trailingAction = {
                IconButton("Search", {}, look = IconButtonLook.Bare) { Symbol(Res.drawable.symbol_search) }
            },
            motion = days.motion(room),
        ) { MonthPill(days.month, room) }
    }
}

/** A room that rests on its month does not grow, so the panel takes no drags. */
@Composable
private fun ScheduleDays.motion(room: DateRoomState): PanelMotion {
    val dates: @Composable () -> Unit = { DateRoom(room, month, dates, ::select, { month = it }) }
    if (restsAt == DateStop.Week) return room.motion(dates)
    return PanelMotion(expanded = dates).resting(room.motion(dates).restingHeight)
}
