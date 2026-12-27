package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.dateformat.shortWeekday
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.fadeEdges
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * The hours of [days] side by side, one column each, with their [blocks]. Whole-day ones stand in a
 * row above the hours, which is there only when one of the days has any. In a window too low for that
 * row and the hours, it scrolls with them. The rest stand at their
 * time, cut at midnight. On one day those that overlap stand side by side. With several days they lie
 * inset on each other, and each column is named above it, [today] in the accent color.
 *
 * Tapping a block runs [onBlock] with its id, and holding it opens its [blockActions]. Holding an
 * empty time runs [onHold] with it, rounded down to a quarter hour. [scroll] holds how far the hours
 * are scrolled, so grids that share it keep the same hour in view; [rememberTimeGridScroll] makes one.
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
    blockActions: (id: String) -> List<UiAction> = { emptyList() },
    contentPadding: PaddingValues = PaddingValues(),
) {
    val gutter = gutterWidth()
    val wholeDays = remember(days, blocks) { blocks.wholeDaySpans(days) }
    val several = days.size > 1
    val overlap = if (several) Overlap.Inset else Overlap.Beside
    val hours = rememberPageScroll(scroll)
    val card: @Composable (GridBlock, Dp, Int) -> Unit = { block, height, readAt ->
        GridBlockButton(block, height, readAt, blockActions(block.id)) { onBlock(block.id) }
    }
    BoxWithConstraints(modifier) {
        val room = wholeDayRoom(maxHeight - contentPadding.calculateBottomPadding(), several)
        val scrollsAlong = room < wholeDayLeast()
        Column {
            if (several) DayLabels(days, today, Modifier.padding(start = gutter, end = TimeGridTokens.end))
            if (!scrollsAlong) {
                Box(Modifier.heightIn(max = room)) { WholeDayRow(wholeDays, days.size, gutter, card) }
            }
            Column(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .fadeEdges(hours, TimeGridTokens.fade)
                    .verticalScroll(hours),
            ) {
                if (scrollsAlong) WholeDayRow(wholeDays, days.size, gutter, card)
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(contentPadding)
                        .height(dayHeight)
                        .hourLines(gutter)
                        .padding(start = gutter, end = TimeGridTokens.end)
                        .columnLines(days.size)
                        .loneDayInset(days.size),
                ) {
                    days.forEach { day ->
                        key(day) {
                            val heading = "${day.dayOfWeek.fullName} ${day.day}".takeIf { several }
                            val column = Modifier.weight(1f).fillMaxHeight()
                            DayColumn(day, blocks, overlap, heading, onHold, column, card)
                        }
                    }
                }
            }
        }
    }
}

/**
 * What the whole-day row may take of the [height] above what floats over the grid: the rest goes to the
 * names of [several] days and to a stretch of hours that can still be touched.
 */
@Composable
private fun wholeDayRoom(
    height: Dp,
    several: Boolean,
): Dp {
    val name = with(LocalDensity.current) { TimeGridTokens.columnLabelLine.toDp() }
    val names = if (several) TimeGridTokens.dayLabelTop + name + TimeGridTokens.dayLabelBottom else 0.dp
    return (height - names - Sizes.touchTarget).coerceAtLeast(0.dp)
}

@Composable
private fun DayLabels(
    days: List<LocalDate>,
    today: LocalDate,
    modifier: Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(top = TimeGridTokens.dayLabelTop, bottom = TimeGridTokens.dayLabelBottom),
    ) {
        days.forEach { day ->
            ColumnLabel("${shortWeekday(day.dayOfWeek)} ${day.day}", Modifier.weight(1f), today = day == today)
        }
    }
}
