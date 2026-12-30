package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import com.otusfoss.core.designsystem.theme.tokens.content.TimeGridTokens
import kotlin.math.roundToInt

/** A day's column with a card in each of [slots], drawn by [card] at the height it is given. */
@Composable
internal fun SlotLayout(
    slots: List<Slot>,
    modifier: Modifier = Modifier,
    card: @Composable (Segment, Dp) -> Unit,
) {
    Layout(
        content = {
            slots.forEach { slot ->
                val drawn = slot.segment.drawn
                // A seam above and below, so back to back blocks keep their own corners.
                val height = minutesHigh(drawn.end - drawn.start) - TimeGridTokens.blockSeam * 2
                key(slot.segment.block.id) { card(slot.segment, height) }
            }
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val width = constraints.maxWidth
        val side = TimeGridTokens.blockSide.roundToPx()
        val top = (TimeGridTokens.edge + TimeGridTokens.blockSeam).toPx()
        val cards =
            measurables.zip(slots) { measurable, slot ->
                val from = (slot.left * width).roundToInt() + side
                val to = ((slot.left + slot.width) * width).roundToInt() - side
                val y = (top + minutesHigh(slot.segment.drawn.start).toPx()).roundToInt()
                measurable.measure(Constraints.fixedWidth((to - from).coerceAtLeast(0))) to IntOffset(from, y)
            }
        layout(width, constraints.maxHeight) { cards.forEach { (card, at) -> card.placeRelative(at) } }
    }
}
