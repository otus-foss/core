package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.day.components.DayMinutes
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.atTime

/**
 * One [day] of a [TimeGrid]: its timed blocks, the empty time that can be held, and, for screen
 * readers, the free stretches between the busy blocks. A [heading] names the day where there are several,
 * and [card] draws a block, given its height and its place in the reading order.
 */
@Composable
internal fun DayColumn(
    day: LocalDate,
    blocks: List<GridBlock>,
    overlap: Overlap,
    heading: String?,
    onHold: (LocalDateTime) -> Unit,
    modifier: Modifier = Modifier,
    card: @Composable (GridBlock, height: Dp, readAt: Int) -> Unit,
) {
    val timed = remember(day, blocks) { blocks.filterNot { it.wholeDay }.segmentsOn(day) }
    val sharedStart = sharedStartMinutes()
    val slots = remember(timed, overlap, sharedStart) { placeSegments(timed, overlap, sharedStart) }
    val free = remember(timed) { freeTimes(timed.filter { it.block.busy }) }
    Box(modifier.semantics { isTraversalGroup = true }) {
        HoldSurface({ onHold(day.atMinute(it)) }, Modifier.fillMaxSize())
        if (heading != null) ColumnHeading(heading)
        free.forEach { FreeTime(it) { onHold(day.atMinute(startIn(it))) } }
        SlotLayout(slots, Modifier.fillMaxSize()) { segment, height ->
            card(segment.block, height, segment.minutes.start)
        }
    }
}

/** Says whose column follows. Screen readers need it where one grid holds several. */
@Composable
internal fun ColumnHeading(name: String) {
    Box(
        Modifier.fillMaxWidth().height(TimeGridTokens.edge).semantics {
            heading()
            contentDescription = name
            traversalIndex = BEFORE_MIDNIGHT
        },
    )
}

/** Calls [onHold] with the minute under a finger that stays, rounded down to a quarter hour. */
@Composable
private fun HoldSurface(
    onHold: (minute: Int) -> Unit,
    modifier: Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val held by rememberUpdatedState(onHold)
    Box(
        modifier.pointerInput(haptics) {
            val edge = TimeGridTokens.edge.toPx()
            val hour = TimeGridTokens.hourHeight.toPx()
            detectTapGestures(
                onLongPress = { at ->
                    val minute = ((at.y - edge) / hour * MINUTES_PER_HOUR).toInt().coerceIn(0, DAY_MINUTES - 1)
                    haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    held(minute - minute % TimeGridTokens.HOLD_MINUTES)
                },
            )
        },
    )
}

/** A free stretch for screen readers, which lets touches through to what is beneath. */
@Composable
private fun FreeTime(
    free: DayMinutes,
    onBook: () -> Unit,
) {
    Box(
        Modifier
            .offset(y = TimeGridTokens.edge + minutesHigh(free.start))
            .fillMaxWidth()
            .height(minutesHigh(free.end - free.start))
            .semantics {
                contentDescription = freeLabel(free)
                traversalIndex = free.start.toFloat()
                role = Role.Button
                onClick(label = "New event") {
                    onBook()
                    true
                }
            },
    )
}

private fun LocalDate.atMinute(minute: Int): LocalDateTime =
    atTime(LocalTime(minute / MINUTES_PER_HOUR, minute % MINUTES_PER_HOUR))

private const val BEFORE_MIDNIGHT = -1f
