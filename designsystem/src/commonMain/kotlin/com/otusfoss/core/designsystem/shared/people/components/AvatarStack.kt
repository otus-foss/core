package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * Up to [ControlTokens.CHIP_AVATAR_LIMIT] overlapping avatars, then an optional 14 sp `text2`
 * [label], such as a first name or "+3". Larger avatars of [size] overlap in proportion, unless
 * [overlap] says how far.
 * Every avatar that covers another has a [ring] in the color of the surface under the stack, which
 * keeps two gray ones apart.
 */
@Composable
internal fun AvatarStack(
    avatars: List<ChipAvatar>,
    modifier: Modifier = Modifier,
    label: String? = null,
    ring: Color = OtusColors.bgRegular,
    size: Dp = Sizes.iconSize,
    overlap: Dp = proportionalOverlap(size),
) {
    val ringWidth = if (size > Sizes.iconSize) PanelTokens.stackRing else Sizes.borderWidth
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(Spacing.iconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(-overlap)) {
            avatars.take(ControlTokens.CHIP_AVATAR_LIMIT).forEachIndexed { index, avatar ->
                PersonAvatar(avatar, size, if (index > 0) Modifier.stackRing(ring, ringWidth) else Modifier)
            }
        }
        if (label != null) {
            Text(
                label,
                style = panelTextStyle(),
                color = OtusColors.text2,
                fontSize = TypeScale.label,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** A ring around the avatar rather than over its edge, so every avatar of the stack keeps its size. */
private fun Modifier.stackRing(
    color: Color,
    width: Dp,
): Modifier = drawBehind { drawCircle(color, size.minDimension / 2 + width.toPx()) }

private fun proportionalOverlap(size: Dp): Dp = ControlTokens.chipAvatarOverlap * (size / Sizes.iconSize)

/**
 * [avatars] on a surface of color [ring] beside a title that names them, hidden from screen readers, since
 * their initials would only repeat the title.
 */
@Composable
internal fun SilentAvatarStack(
    avatars: List<ChipAvatar>,
    size: Dp,
    ring: Color = OtusColors.bgDark,
    overlap: Dp = proportionalOverlap(size),
) {
    AvatarStack(avatars, Modifier.clearAndSetSemantics {}, ring = ring, size = size, overlap = overlap)
}
