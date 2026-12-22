package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.day.components.BlockFace
import com.otusfoss.core.designsystem.shared.day.components.DayBlockCard
import com.otusfoss.core.designsystem.shared.day.components.DayBlockLook
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens

/** [block] as it stands on a grid, [height] tall. */
@Composable
internal fun GridBlockCard(
    block: GridBlock,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val face = BlockFace(block.title, block.place, block.color, block.proposed, block.description)
    DayBlockCard(face, height, modifier, DayBlockLook.Raised)
}

/** Makes a block a button that runs [onOpen], read in the order of [readAt] among its neighbors. */
@Composable
internal fun Modifier.opensBlock(
    onOpen: () -> Unit,
    readAt: Int,
): Modifier {
    val interactions = remember { MutableInteractionSource() }
    return semantics { traversalIndex = readAt.toFloat() }
        .clickable(interactions, indication = null, onClickLabel = "Open", role = Role.Button, onClick = onOpen)
        .controlPressFeedback(interactions, SmoothCornerShape(DayTokens.blockRadius))
}
