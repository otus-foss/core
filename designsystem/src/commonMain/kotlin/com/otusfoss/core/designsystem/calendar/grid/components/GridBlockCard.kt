package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.day.components.BlockFace
import com.otusfoss.core.designsystem.shared.day.components.DayBlockCard
import com.otusfoss.core.designsystem.shared.day.components.DayBlockLook
import com.otusfoss.core.designsystem.shared.day.elements.spokenAnswer
import com.otusfoss.core.designsystem.shared.overlays.components.HoldMenu
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.content.DayTokens

/** [block] as it stands on a grid, [height] tall. */
@Composable
internal fun GridBlockCard(
    block: GridBlock,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    val spoken = block.description.spokenAnswer(block.proposed, block.declined)
    val face = BlockFace(block.title, block.place, block.color, block.proposed, spoken, block.declined)
    DayBlockCard(face, height, modifier, DayBlockLook.Raised)
}

/**
 * [block] as a button that runs [onOpen], and [actions] in a menu while it is held. It is read in the
 * order of [readAt] among its neighbors.
 */
@Composable
internal fun GridBlockButton(
    block: GridBlock,
    height: Dp,
    readAt: Int,
    actions: List<UiAction>,
    onOpen: () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    HoldMenu(block.id, actions) { onHold ->
        GridBlockCard(
            block,
            height,
            Modifier
                .fillMaxWidth()
                .semantics { traversalIndex = readAt.toFloat() }
                .combinedClickable(
                    interactions,
                    indication = null,
                    onClickLabel = "Open",
                    role = Role.Button,
                    onLongClick = onHold,
                    onClick = onOpen,
                ).controlPressFeedback(interactions, SmoothCornerShape(DayTokens.blockRadius)),
        )
    }
}
