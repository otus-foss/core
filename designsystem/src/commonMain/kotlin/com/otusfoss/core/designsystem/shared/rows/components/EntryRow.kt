package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens

/**
 * One entry of a list, such as a mail or a person, flat on its surface: the [leading] avatar, which
 * turns into a check while the entry is selected, then the [content]. [taps] says what a tap and
 * a hold do; without [taps] the row only shows its entry, which screen readers hear as one. Space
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
    CompositionLocalProvider(LocalOnSelectedFill provides selected) {
        Row(
            modifier
                .fillMaxWidth()
                .entryFill(selection)
                .semantics { if (selection != null) this.selected = selected }
                .entryTaps(taps)
                .padding(EntryTokens.paddingHorizontal, size.paddingVertical),
            horizontalArrangement = Arrangement.spacedBy(EntryTokens.contentGap),
            verticalAlignment = verticalAlignment,
        ) {
            SelectableLeading(selected, EntryTokens.avatarSize, leading = leading)
            content()
        }
    }
}

/**
 * What tapping an [EntryRow] does, and holding it, such as starting a selection. Screen readers
 * name the hold by [onLongClickLabel].
 */
public class EntryTaps(
    public val onClick: () -> Unit,
    public val onLongClick: (() -> Unit)? = null,
    public val onLongClickLabel: String? = null,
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
