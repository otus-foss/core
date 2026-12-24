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
    val headerAvatarSize: Dp = 160.dp
    val headerGap: Dp = 6.dp
    val photoBadgeSize: Dp = 32.dp
    val photoBadgeIconSize: Dp = 18.dp

    /** A person's sheet: the avatar over the name, the gaps under each, and the room below the address. */
    val sheetAvatarSize: Dp = 88.dp
    val sheetAvatarGap: Dp = 12.dp
    val sheetNameGap: Dp = 4.dp
    val sheetPersonBottom: Dp = Spacing.xl
    val sheetActionsBottom: Dp = 8.dp
    val valueRowHeight: Dp = 60.dp

    // The same height as an InputField, so every field of the contact editor lines up.
    val fieldHeight: Dp = Sizes.touchTarget
    val labelChipHeight: Dp = 28.dp
}
