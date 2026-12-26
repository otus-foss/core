package com.otusfoss.core.designsystem.calendar.month.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.dateformat.fullName
import com.otusfoss.core.designsystem.calendar.month.elements.DatePose
import com.otusfoss.core.designsystem.calendar.month.elements.DateScene
import com.otusfoss.core.designsystem.calendar.month.elements.DateTarget
import com.otusfoss.core.designsystem.calendar.month.elements.DateTargetLook
import com.otusfoss.core.designsystem.calendar.month.elements.allows
import com.otusfoss.core.designsystem.calendar.month.elements.spoken
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.CalendarTokens
import kotlinx.datetime.Month
import kotlinx.datetime.YearMonth
import kotlinx.datetime.yearMonth
import kotlin.math.roundToInt

/** A tap target over each day that shows: the strip's week while closed, every week once open. */
@Composable
internal fun DayTargets(
    scene: DateScene,
    poses: DatePoses,
    stage: DateStage,
    taps: DateTaps,
) {
    val open by remember(stage) { derivedStateOf { stage.position() > 0f } }
    val rows = if (open) scene.weeks.indices else scene.focusRow..scene.focusRow
    val days = rows.flatMap { row -> scene.weeks[row].mapIndexed { column, day -> Triple(row, column, day) } }
    val named by remember(stage) { derivedStateOf { stage.named() > 0f } }
    val press =
        remember(named) {
            Modifier
                .padding(horizontal = DateRoomTokens.fillInset, vertical = DateRoomTokens.rowGap / 2)
                .widthIn(max = if (named) Dp.Infinity else DateRoomTokens.fillMaxWidth)
                .fillMaxSize()
        }
    val shape = remember { SmoothCornerShape(DateRoomTokens.fillRadius) }
    Placed(
        rects = { width, height ->
            val pose = poses.at(width, height)
            days.map { (row, column) -> pose.dayRect(row, column, height) }
        },
    ) {
        days.forEach { (row, column, day) ->
            key(day) {
                val selected = scene.dates.showsSelection && day in scene.page.selected
                val enabled = scene.dates.allows(day)
                val spoken = scene.dates.spoken(day, scene.places[row].events[column])
                val look = DateTargetLook(spoken, selected, shape, press, taps.turns, enabled)
                DateTarget(look, { taps.onDay(day) })
            }
        }
    }
}

/** A tap target over each month of the year. */
@Composable
internal fun MonthTargets(
    scene: DateScene,
    poses: DatePoses,
    taps: DateTaps,
) {
    val year = scene.page.month.year
    val shape = remember { SmoothCornerShape(CornerTokens.chip) }
    val selected = scene.page.selected.start.yearMonth
    Placed(
        rects = { width, height ->
            val geometry = poses.at(width, height).year
            Month.entries.indices.map(geometry::block)
        },
    ) {
        Month.entries.forEach { month ->
            val shown = YearMonth(year, month)
            key(shown) {
                val name = "${month.fullName} $year"
                val look = DateTargetLook(name, shown == selected, shape, actions = taps.turns)
                DateTarget(look, { taps.onMonth(shown) })
            }
        }
    }
}

/**
 * The day's whole place, so the gaps between fills take taps too. It ends with the page at [bottom],
 * or scrolling to the last week would go on to move the panel.
 */
private fun DatePose.dayRect(
    row: Int,
    column: Int,
    bottom: Float,
): Rect {
    val day = grid.day(row, column.toFloat(), open)
    val fill = grid.fill(row, column.toFloat(), column.toFloat(), open)
    return Rect(day.left, day.top, day.right, day.bottom.coerceAtMost(maxOf(bottom, fill.bottom)))
}

/** Puts each child on its rect, read in layout, so a dragged page moves them without recomposing. */
@Composable
private fun Placed(
    rects: (width: Float, height: Float) -> List<Rect>,
    content: @Composable () -> Unit,
) {
    Layout(content) { measurables, constraints ->
        val at = rects(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())
        val placed =
            measurables.mapIndexed { index, measurable ->
                val rect = at[index]
                val width = rect.width.roundToInt().coerceAtLeast(0)
                measurable.measure(Constraints.fixed(width, rect.height.roundToInt().coerceAtLeast(0)))
            }
        layout(constraints.maxWidth, constraints.maxHeight) {
            placed.forEachIndexed { index, item -> item.place(at[index].left.roundToInt(), at[index].top.roundToInt()) }
        }
    }
}
