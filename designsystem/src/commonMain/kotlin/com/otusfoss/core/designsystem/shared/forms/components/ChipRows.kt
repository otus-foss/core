package com.otusfoss.core.designsystem.shared.forms.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens

/**
 * The [chips] of a line, wrapping as needed, with the [field] for the next one after them. While
 * [editing], a field with too little room beside the last chip takes a row of its own. At rest it waits
 * under the end of the last row, so a full row leaves no empty one below it.
 */
@Composable
internal fun ChipRows(
    editing: Boolean,
    field: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    chips: @Composable () -> Unit,
) {
    Layout(contents = listOf(chips, field), modifier) { (chipItems, fieldItem), constraints ->
        val gap = FormTokens.recipientGap.roundToPx()
        val fieldRoom = FormTokens.minAddressWidth.roundToPx()
        val width = constraints.maxWidth
        val chipRows = chipItems.map { it.measure(Constraints(maxWidth = width)) }.inRows(width, gap)
        val left = width - chipRows.lastOrNull().orEmpty().extent(gap)
        val ownRow = editing && left < fieldRoom
        val fieldWidth = if (ownRow) width else left.coerceIn(fieldRoom.coerceAtMost(width), width)
        val fieldBox = fieldItem.single().measure(Constraints.fixedWidth(fieldWidth))
        val rows = if (ownRow || chipRows.isEmpty()) chipRows + listOf(emptyList()) else chipRows
        val heights =
            rows.mapIndexed { index, row ->
                maxOf(row.maxOfOrNull { it.height } ?: 0, if (index == rows.lastIndex) fieldBox.height else 0)
            }

        layout(width, heights.sum() + gap * (rows.size - 1)) {
            rows.foldIndexed(0) { index, top, row ->
                val height = heights[index]
                val centered = { box: Placeable -> top + Alignment.CenterVertically.align(box.height, height) }
                // Before the chips of its row, so a tap on a chip never lands on the field.
                if (index == rows.lastIndex) fieldBox.placeRelative(width - fieldWidth, centered(fieldBox))
                row.fold(0) { start, chip ->
                    chip.placeRelative(start, centered(chip))
                    start + chip.width + gap
                }
                top + height + gap
            }
        }
    }
}

private fun List<Placeable>.inRows(
    width: Int,
    gap: Int,
): List<List<Placeable>> =
    fold(emptyList()) { rows, chip ->
        val last = rows.lastOrNull()
        if (last != null && last.extent(gap) + chip.width <= width) {
            rows.dropLast(1) + listOf(last + chip)
        } else {
            rows + listOf(listOf(chip))
        }
    }

/** How far a row reaches, with the gap after its last chip. */
private fun List<Placeable>.extent(gap: Int): Int = sumOf { it.width + gap }
