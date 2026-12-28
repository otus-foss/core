package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.shared.actionbar.elements.BarIconButton
import com.otusfoss.core.designsystem.shared.actionbar.elements.BarTextButton
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import kotlin.math.roundToInt

/**
 * The bar's secondary [actions] in one surface. A button with a menu grows the group into it, and
 * a drag up anywhere on the group grows it into [allActions]; see [GroupMenu]. The open menu
 * draws the group's icons again, so the group's own hide at once. [onSurface] fills it for a card or sheet.
 */
@Composable
internal fun SecondaryGroup(
    actions: List<BarAction>,
    onAdd: (() -> Unit)?,
    allActions: List<UiAction>,
    onSurface: Boolean,
    modifier: Modifier,
) {
    val shape = SmoothCornerShape(ActionBarTokens.radius)
    val menu = rememberGroupMenu()
    val statusBar = WindowInsets.statusBars.getTop(LocalDensity.current)
    val oneRow = with(LocalDensity.current) { Sizes.touchTarget.toPx() }
    val hidden by animateFloatAsState(
        if (menu.actions.isEmpty()) 1f else 0f,
        motionTween(MotionSpeed.Quick),
        label = "Group icons",
    )
    // The bar sets the group's width; while it moves in, the icons keep their places and clip.
    Box(
        modifier
            .height(ActionBarTokens.height)
            .onSizeChanged { menu.group = it }
            .onGloballyPositioned {
                // Without room for one row above, such as at the window's top, the popup moves down instead.
                val above = it.positionInWindow().y - menu.gap - statusBar
                menu.headroom = if (above < oneRow) Constraints.Infinity else above.roundToInt()
            }.pullsUp(menu, allActions)
            .clip(shape)
            .then(if (onSurface) Modifier.background(OtusColors.bgLight) else Modifier.raisedSurface(shape)),
    ) {
        GroupIcons(actions, onAdd, Modifier.align(Alignment.CenterStart).graphicsLayer { alpha = hidden }) {
            if (it.menu.isEmpty()) it.action.onClick() else menu.open(it.menu)
        }
        menu.Shown {
            // A tap on the open menu's group closes it first, and runs the action if it has no menu.
            val add = onAdd?.let { run -> { menu.pick(run) } }
            GroupIcons(actions, add, Modifier.align(Alignment.CenterStart)) {
                menu.pick { if (it.menu.isEmpty()) it.action.onClick() }
            }
        }
    }
}

@Composable
private fun GroupIcons(
    actions: List<BarAction>,
    onAdd: (() -> Unit)?,
    modifier: Modifier,
    onClick: (BarAction) -> Unit,
) {
    Row(
        modifier
            .wrapContentWidth(Alignment.Start, unbounded = true)
            .padding(horizontal = ActionBarTokens.groupPadding),
        horizontalArrangement = Arrangement.spacedBy(ActionBarTokens.slotGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        actions.forEach { GroupButton(it) { onClick(it) } }
        if (onAdd != null) BarIconButton("Add action", Res.drawable.symbol_add, onAdd)
    }
}

/** An action of the group: its symbol, or its label as a word when it has none. */
@Composable
private fun GroupButton(
    action: BarAction,
    onClick: () -> Unit,
) {
    val symbol = action.symbol
    if (symbol == null) {
        BarTextButton(action.action.label, onClick, enabled = action.action.enabled, on = action.on)
    } else {
        BarIconButton(action.action.label, symbol, onClick, enabled = action.action.enabled)
    }
}
