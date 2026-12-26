package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.calendar.month.elements.CalendarDates
import com.otusfoss.core.designsystem.calendar.month.elements.monthWeeks
import com.otusfoss.core.designsystem.calendar.month.elements.pageOf
import com.otusfoss.core.designsystem.calendar.month.elements.rememberDateGlyphs
import com.otusfoss.core.designsystem.calendar.month.elements.rememberDateSizes
import com.otusfoss.core.designsystem.calendar.month.elements.selectionFrom
import com.otusfoss.core.designsystem.theme.motion.motionTween
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth

/**
 * The selected day's week with its dots. A tap on a day gives [onSelect] the selection moved
 * there, and a sideways swipe the same weekdays a week on or back.
 */
@Composable
public fun WeekStrip(
    dates: CalendarDates,
    onSelect: (ClosedRange<LocalDate>) -> Unit,
    modifier: Modifier = Modifier,
) {
    val stage = remember { DateStage({ 0f }) }
    val height = rememberDateSizes().strip
    val glyphs = rememberDateGlyphs()
    DateSlider(
        pageOf(dates.selected.start.yearMonth, dates.selected, dates.weekStart),
        dateTurns(DateStop.Week, dates),
        onTurn = { onSelect(it.selected) },
        modifier.fillMaxWidth().height(height),
    ) { page, turns ->
        val taps = DateTaps(onDay = { onSelect(dates.selectionFrom(it)) }, turns = turns)
        DatePageView(page, dates.copy(selected = page.selected), stage, glyphs, taps)
    }
}

/**
 * [month]'s weeks under their weekday letters, as wide as it is given and as tall as its weeks. A
 * tap on a day gives [onSelect] that day, and [onShow] its month when it is another one. A
 * sideways swipe gives [onShow] the month after or before. A grid that is not [dotted] keeps no room
 * for dots, so its numbers are in the middle of their fill.
 */
@Composable
public fun MonthGrid(
    month: YearMonth,
    dates: CalendarDates,
    onSelect: (LocalDate) -> Unit,
    onShow: (YearMonth) -> Unit,
    modifier: Modifier = Modifier,
    dotted: Boolean = true,
) {
    val sizes = rememberDateSizes()
    val stage = remember(dotted) { DateStage({ 1f }, side = 0.dp, top = 0.dp, dotted = dotted) }
    val height by animateDpAsState(sizes.grid(monthWeeks(month, dates.weekStart).size), motionTween(), "Month height")
    val glyphs = rememberDateGlyphs()
    DateSlider(
        pageOf(month, dates.selected, dates.weekStart),
        dateTurns(DateStop.Month, dates),
        onTurn = { onShow(it.month) },
        modifier.fillMaxWidth().height(height),
    ) { page, turns ->
        val taps =
            DateTaps(
                onDay = { day ->
                    if (day.yearMonth != month) onShow(day.yearMonth)
                    onSelect(day)
                },
                turns = turns,
            )
        DatePageView(page, dates, stage, glyphs, taps)
    }
}
