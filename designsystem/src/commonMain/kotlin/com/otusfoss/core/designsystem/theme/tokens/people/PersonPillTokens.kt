package com.otusfoss.core.designsystem.theme.tokens.people

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/** Person pills: a recipient in a field, and a person among the facts of a mail. */
internal object PersonPillTokens {
    /** The gap between a pill's avatar and its name. */
    public val gap: Dp = 8.dp

    /** A person among the facts of a mail: the avatar and the room at the ends. */
    public val compactAvatarSize: Dp = 22.dp
    public val compactStart: Dp = 7.dp
    public val compactEnd: Dp = Spacing.l

    /** A recipient chip: its avatar and height. */
    public val recipientAvatarSize: Dp = 28.dp
    public val recipientHeight: Dp = 40.dp
    public val recipientStart: Dp = Spacing.s
    public val recipientEnd: Dp = 14.dp

    /** The mark before an address that is not finished, and its inset, as its glyph is smaller than an avatar. */
    public val problemIconSize: Dp = 18.dp
    public val problemStart: Dp = Spacing.l
}
