package com.otusfoss.core.designsystem.theme.tokens.people

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** Sizes of the contact list, a contact's page and its editor. */
internal object ContactTokens {
    /** A person's row in a sheet: its height, its avatar, and the gap after it. */
    val rowHeight: Dp = 64.dp
    val avatarSize: Dp = 44.dp
    val rowGap: Dp = 14.dp
    val detailSize: TextUnit = TypeScale.detail

    /** The least room an editor's field keeps to type in, below which its label moves to a line of its own. */
    val fieldMinWidth: Dp = 96.dp

    /** A contact's page: the avatar, the lines under it, and the room above and below both. */
    val headerAvatarSize: Dp = 120.dp
    val headerGap: Dp = 10.dp
    val headerTop: Dp = 12.dp
    val headerBottom: Dp = 8.dp

    /** The pen on an avatar that can be edited: its disc, the ring around it, and how far both leave the avatar. */
    val penSize: Dp = 40.dp
    val penIconSize: Dp = 18.dp
    val penRing: Dp = 4.dp
    val penOverhangEnd: Dp = 6.dp + penRing
    val penOverhangBottom: Dp = 2.dp + penRing

    /** A person's sheet: the gaps under the avatar and the name, and the room below the address. */
    val sheetAvatarGap: Dp = 12.dp
    val sheetNameGap: Dp = 4.dp
    val sheetPersonBottom: Dp = Spacing.xl
    val sheetActionsBottom: Dp = 8.dp

    /** The arrows after a field's label, which open its choices. */
    val labelArrowsSize: Dp = 14.dp
}
