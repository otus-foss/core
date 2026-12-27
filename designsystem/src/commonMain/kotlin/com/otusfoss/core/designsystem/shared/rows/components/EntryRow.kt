package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.feedback.components.LocalRefreshAction
import com.otusfoss.core.designsystem.shared.swipe.components.LocalSwipeActions
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens

/**
 * One entry of a list, such as a mail or a person, flat on its surface: the [leading] avatar, which
 * turns into a check while the entry is selected, then the [content]. [taps] says what a tap and
 * a hold do, on the row and on its avatar's side, which reaches over the row's whole height; without
 * [taps] the row only shows its entry, which screen readers hear as one. Space
 * entries [EntryTokens.gap] apart and inset them by the page's inset; [rowSelection] works out each
 * entry's [selection]. [size] sets the room above and below.
 *
 * A selected entry fills with `selectedFill`. Where [RowSelection.joinedAbove] or
 * [RowSelection.joinedBelow] says a selected neighbor touches it, its corners round less, so a run of
 * selected entries reads as one block.
 */
@Composable
internal fun EntryRow(
    taps: EntryTaps?,
    leading: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    selection: RowSelection? = null,
    size: EntrySize = EntrySize.Compact,
    verticalAlignment: Alignment.Vertical = Alignment.Top,
    content: @Composable RowScope.() -> Unit,
) {
    val selected = selection?.selected == true
    val avatarPresses = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalOnSelectedFill provides selected) {
        Box(
            modifier
                .fillMaxWidth()
                .entryFill(selection)
                .semantics { if (selection != null) this.selected = selected }
                .rowActions(selectAction(taps?.onSelect.takeIf { selection == null }))
                .entryTaps(taps),
            propagateMinConstraints = true,
        ) {
            Row(
                Modifier.padding(EntryTokens.paddingHorizontal, size.paddingVertical),
                horizontalArrangement = Arrangement.spacedBy(EntryTokens.contentGap),
                verticalAlignment = verticalAlignment,
            ) {
                Box {
                    SelectableLeading(selected, EntryTokens.avatarSize, leading = leading)
                    Box(Modifier.matchParentSize().clip(CircleShape).indication(avatarPresses, LocalIndication.current))
                }
                content()
            }
            taps?.onSelect?.let { AvatarSide(avatarPresses, it) }
        }
    }
}

/**
 * The part of a row that selects it, from its start edge to halfway between the avatar and the text.
 * Its [presses] show on the avatar. Keyboards and screen readers stop once per row, so they skip it;
 * see [selectAction].
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BoxScope.AvatarSide(
    presses: MutableInteractionSource,
    onSelect: () -> Unit,
) = Box(
    Modifier
        .matchParentSize()
        .wrapContentWidth(Alignment.Start)
        .width(EntryTokens.avatarSideWidth)
        .clearAndSetSemantics {}
        .focusProperties { canFocus = false }
        .combinedClickable(presses, indication = null, onLongClick = onSelect, onClick = onSelect),
)

/**
 * Offers [onSelect] to screen readers, which cannot tell the avatar's side from the rest of the row;
 * [rowActions] lists it.
 */
private fun selectAction(onSelect: (() -> Unit)?): CustomAccessibilityAction? =
    onSelect?.let {
        CustomAccessibilityAction("Select") {
            it()
            true
        }
    }

/**
 * Lists a row's [own] action, the swipes around it, and the refresh of its list as custom actions.
 * They are one list, since a screen reader takes the nearest one only.
 */
@Composable
internal fun Modifier.rowActions(own: CustomAccessibilityAction? = null): Modifier {
    val refresh = LocalRefreshAction.current
    if (own == null && refresh == null) return this
    val actions = listOfNotNull(own) + LocalSwipeActions.current + listOfNotNull(refresh)
    return semantics { customActions = actions }
}

/**
 * What tapping an [EntryRow] does, and holding it, such as opening a preview. Screen readers name the
 * hold by [onLongClickLabel]. A tap or a hold on the avatar's side runs [onSelect] instead, which
 * selects the row or deselects it; without it the avatar does what the rest of the row does. Keep it
 * while the list is selecting, so a drag that began on an avatar goes on.
 */
public class EntryTaps(
    public val onClick: () -> Unit,
    public val onLongClick: (() -> Unit)? = null,
    public val onLongClickLabel: String? = null,
    public val onSelect: (() -> Unit)? = null,
)

@OptIn(ExperimentalFoundationApi::class)
private fun Modifier.entryTaps(taps: EntryTaps?): Modifier =
    if (taps == null) {
        semantics(mergeDescendants = true) {}
    } else {
        combinedClickable(
            role = Role.Button,
            onLongClickLabel = taps.onLongClickLabel,
            onLongClick = taps.onLongClick,
            onClick = taps.onClick,
        )
    }

/** `selectedFill` while selected, and nothing otherwise, so the row lies flat on any surface. */
@Composable
private fun Modifier.entryFill(selection: RowSelection?): Modifier {
    val fill = OtusColors.selectedFill
    val shown = animateColorAsState(if (selection?.selected == true) fill else fill.copy(alpha = 0f), motionTween())
    val top = entryCorner(selection?.joinedAbove == true)
    val bottom = entryCorner(selection?.joinedBelow == true)
    val shape = SmoothCornerShape(top, top, bottom, bottom)
    return clip(shape).background(shown.value)
}

@Composable
private fun entryCorner(joined: Boolean): Dp =
    animateDpAsState(if (joined) EntryTokens.innerRadius else EntryTokens.radius, motionTween()).value
