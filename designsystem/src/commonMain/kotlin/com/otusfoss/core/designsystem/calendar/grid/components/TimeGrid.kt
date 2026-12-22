package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.dateformat.shortWeekday
import com.otusfoss.core.designsystem.shared.day.components.fadeEdges
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * The hours of [days] side by side, one column each, with their [blocks]. Whole-day ones stand in a
 * row above the hours, which is there only when one of the days has any. The rest stand at their
 * time, cut at midnight, and share a column as [overlap] says. With several days each column is named
 * above it, [today] in the accent color.
 *
 * Tapping a block runs [onBlock] with its id. Holding an empty time runs [onHold] with it, rounded
 * down to a quarter hour. [scroll] moves the hours; [rememberTimeGridScroll] makes one.
 * [contentPadding] keeps the last hour clear of what floats over it, such as the action bar.
 */
@Composable
public fun TimeGrid(
    days: List<LocalDate>,
    blocks: List<GridBlock>,
    today: LocalDate,
    scroll: ScrollState,
    onBlock: (id: String) -> Unit,
    onHold: (LocalDateTime) -> Unit,
    modifier: Modifier = Modifier,
    overlap: Overlap = if (days.size == 1) Overlap.Beside else Overlap.Inset,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val gutter = gutterWidth()
    val wholeDays = remember(days, blocks) { blocks.wholeDaySpans(days) }
    val several = days.size > 1
    Column(modifier) {
        if (several) DayLabels(days, today, Modifier.padding(start = gutter, end = TimeGridTokens.end))
        WholeDayRow(wholeDays, days.size, gutter, onBlock)
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .fadeEdges(scroll, TimeGridTokens.fade)
                .verticalScroll(scroll),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(contentPadding)
                    .height(dayHeight)
                    .hourLines(gutter)
                    .padding(start = gutter, end = TimeGridTokens.end)
                    .columnLines(days.size),
            ) {
                days.forEach { day ->
                    key(day) {
                        val heading = "${day.dayOfWeek.fullName} ${day.day}".takeIf { several }
                        val column = Modifier.weight(1f).fillMaxHeight()
                        DayColumn(day, blocks, overlap, heading, onBlock, onHold, column)
                    }
                }
            }
        }
    }
}

@Composable
private fun DayLabels(
    days: List<LocalDate>,
    today: LocalDate,
    modifier: Modifier,
) {
    Row(modifier.fillMaxWidth().padding(bottom = TimeGridTokens.columnLabelGap)) {
        days.forEach { day ->
            ColumnLabel("${shortWeekday(day.dayOfWeek)} ${day.day}", Modifier.weight(1f), today = day == today)
        }
    }
}
