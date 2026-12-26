package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.fadeEdges
import com.otusfoss.core.designsystem.shared.controls.elements.sidewaysFade
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

/**
 * One [day] with a column per person, so their free and busy times line up. The hours stay put
 * while more than three people, or fewer with large text, scroll sideways, and part of the next
 * column shows that they do. [outline] marks a
 * proposed time across every column, and the grid scrolls to it when it moves out of sight. Blocks
 * show their titles without places.
 * [scroll] and [contentPadding] work as in a [TimeGrid].
 */
@Composable
public fun AvailabilityGrid(
    day: LocalDate,
    columns: List<AvailabilityColumn>,
    scroll: ScrollState,
    modifier: Modifier = Modifier,
    outline: ClosedRange<LocalDateTime>? = null,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val gutter = gutterWidth()
    val across = rememberScrollState()
    val proposed = outline?.minutesOn(day)
    RevealTime(proposed, day, scroll, contentPadding.calculateBottomPadding())
    BoxWithConstraints(modifier) {
        val width = personWidth(maxWidth - gutter - TimeGridTokens.end, columns.size)
        val beside = Modifier.padding(start = gutter, end = TimeGridTokens.end)
        Column {
            val names = beside.fillMaxWidth().padding(bottom = TimeGridTokens.personLabelGap)
            Row(names.sidewaysFade(across, TimeGridTokens.sideFade).horizontalScroll(across)) {
                columns.forEach { ColumnLabel(it.name, Modifier.width(width)) }
            }
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .fadeEdges(scroll, TimeGridTokens.fade)
                    .verticalScroll(scroll),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(contentPadding)
                        .height(dayHeight)
                        .hourLines(gutter)
                        .then(beside)
                        .sidewaysFade(across, TimeGridTokens.sideFade)
                        .horizontalScroll(across),
                ) {
                    Row(Modifier.height(dayHeight).columnLines(columns.size)) {
                        columns.forEach { PersonColumn(day, it, Modifier.width(width).fillMaxHeight()) }
                    }
                    if (proposed != null) ProposedOutline(proposed, Modifier.width(width * columns.size))
                }
            }
        }
    }
}

/** As many columns share [room] as fit and there are, three at most, and a part of one more. */
@Composable
private fun personWidth(
    room: Dp,
    people: Int,
): Dp {
    val fit = (room / (TimeGridTokens.personMinWidth * LocalDensity.current.fontScale)).toInt()
    val shown = fit.coerceIn(1, TimeGridTokens.PEOPLE_SHOWN)
    return room / if (people > shown) shown + TimeGridTokens.NEXT_PERSON_PEEK else people.coerceAtLeast(1).toFloat()
}

@Composable
private fun PersonColumn(
    day: LocalDate,
    person: AvailabilityColumn,
    modifier: Modifier,
) {
    val slots =
        remember(day, person) {
            placeSegments(person.blocks.map { it.copy(place = null) }.segmentsOn(day), Overlap.Beside)
        }
    Box(modifier.semantics { isTraversalGroup = true }) {
        ColumnHeading(person.name)
        SlotLayout(slots, Modifier.fillMaxSize()) { segment, height -> GridBlockCard(segment.block, height) }
    }
}
