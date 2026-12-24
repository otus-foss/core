package com.otusfoss.core.designsystem.theme.tokens.controls

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/** Chips, button pairs, toggles, badges on icon buttons, and progress rings. */
public object ControlTokens {
    public val chipPadding: Dp = 10.dp

    /** A chip's inset before its icon, its inset after its label and before a label alone, and the gap between. */
    public val chipIconStart: Dp = 12.dp
    public val chipEnd: Dp = 14.dp
    public val chipGap: Dp = 7.dp
    public val chipDividerHeight: Dp = 14.dp
    public val chipAvatarOverlap: Dp = 6.dp

    /** How much of a label that does not fit fades out at its end, in place of an ellipsis. */
    public val labelFade: Dp = 24.dp

    /** How far each file symbol in a files pill slides under the next, about half the page's width. */
    public val chipFileOverlap: Dp = 9.dp

    /** The gap cut around each overlapping file symbol, so the one below shows where it ends. */
    public val chipFileRing: Dp = 1.5.dp
    public const val CHIP_AVATAR_LIMIT: Int = 4

    /** A button of its own, and the gap between its icon and its label. */
    public val buttonHeight: Dp = 56.dp
    public val buttonIconGap: Dp = 8.dp

    /** Two buttons side by side: their height, the gap between them, and the room beside each label. */
    public val pairHeight: Dp = 52.dp
    public val pairGap: Dp = 8.dp
    public val pairInset: Dp = Spacing.xl

    /** The room beside the label of a neutral button. */
    internal val neutralInset: Dp = 18.dp

    /** A segmented toggle: its height and the inset of the selected segment, and a compact segment's height. */
    public val toggleHeight: Dp = 48.dp
    public val toggleInset: Dp = 4.dp
    public val segmentHeight: Dp = 44.dp

    /** How far a count reaches past the top end of an icon button. */
    public val badgeOverhang: Dp = 6.dp

    /** How far a section or folder chevron turns when it opens. */
    public const val CHEVRON_OPEN_DEGREES: Float = 90f

    /** A chip's leading symbol, the avatar before an address in a chip, and the gap after a removable chip's avatar. */
    public val chipIconSize: Dp = 18.dp
    public val chipAvatarSize: Dp = 22.dp
    public val chipIconGap: Dp = 6.dp

    /** In a button that names a person: their avatar, and the gap at either side of it. */
    public val buttonAvatarSize: Dp = 26.dp
    public val buttonAvatarGap: Dp = 8.dp

    /** A picked person's name in a chip ends in an ellipsis past this width. */
    public val chipNameMaxWidth: Dp = 160.dp
}
