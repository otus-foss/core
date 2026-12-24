package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.calendar.month.elements.monthDays
import com.otusfoss.core.designsystem.calendar.month.elements.pageOf
import com.otusfoss.core.designsystem.calendar.month.elements.rememberDateGlyphs
import com.otusfoss.core.designsystem.calendar.month.elements.selectionFrom
import com.otusfoss.core.designsystem.theme.motion.motionTween
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth

/**
 * The control panel's room of days: a week strip that opens into its month and then into the year,
 * following the drag, as one drawing. A room that rests on its month opens on that month's events by
 * name instead. Put it in the panel with [DateRoomState.motion].
 *
 * The caller owns the shown [month] and the selection in [dates]. A tap on a day gives [onSelect]
 * the selection moved there, as long as it was, and closes the panel. A sideways swipe turns by a
 * week, which moves the selection, or by a month or a year, which only moves the shown month
 * through [onShow]. A month tapped in the year opens. Closing without picking a day goes back to
 * the selected day's month.
 */
@Composable
public fun DateRoom(
    state: DateRoomState,
    month: YearMonth,
    dates: CalendarDates,
    onSelect: (ClosedRange<LocalDate>) -> Unit,
    onShow: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
) {
    val expansion = state.expansion
    val stop = state.stop
    // What a page shows follows how far the panel is open, so a tapped day's week closes in place.
    val level by remember(state) {
        derivedStateOf {
            when {
                state.position > YEAR_SHOWS -> DateStop.Year
                state.position > 0f -> DateStop.Month
                else -> DateStop.Week
            }
        }
    }
    // Shut, the room is on the selected day's month. Closing from a month without that day goes there at once.
    val away = stop == DateStop.Week && dates.selected.start !in monthDays(month, dates.weekStart)
    val shown = if (level == DateStop.Week || away) dates.selected.start.yearMonth else month
    NavigationBackHandler(
        rememberNavigationEventState(NavigationEventInfo.None),
        isBackEnabled = expansion.stop > 0,
        onBackCompleted = expansion::collapse,
    )
    LaunchedEffect(shown, month) { if (shown != month) onShow(shown) }
    // Each stop of a room that scrolls starts at its top.
    val scroll = rememberScrollState()
    val toTop = motionTween<Float>()
    LaunchedEffect(stop) { scroll.animateScrollTo(0, toTop) }
    val stage = remember(state) { DateStage(state) }
    val glyphs = rememberDateGlyphs()
    DateSlider(
        pageOf(shown, dates.selected, dates.weekStart),
        dateTurns(level, dates),
        onTurn = { turned ->
            if (level == DateStop.Week) onSelect(turned.selected)
            onShow(turned.month)
        },
        modifier.scrollWhenShort(scroll, state.heights.scrolls) { state.heights.short(state.position) },
    ) { page, turns ->
        val taps =
            DateTaps(
                onDay = { day ->
                    onSelect(dates.selectionFrom(day))
                    expansion.collapse()
                },
                onMonth = { picked ->
                    onShow(picked)
                    state.show(DateStop.Month)
                },
                turns = turns,
            )
        DatePageView(page, dates.copy(selected = page.selected), stage, glyphs, taps)
    }
}

/** Past this, a page stands for its year rather than its month. */
private const val YEAR_SHOWS = 1.5f
