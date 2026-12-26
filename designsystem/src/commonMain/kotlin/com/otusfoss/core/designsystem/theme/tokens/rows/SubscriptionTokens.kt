package com.otusfoss.core.designsystem.theme.tokens.rows

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Sizes of a newsletter's row on the Subscriptions page; see SubscriptionEntry. */
public object SubscriptionTokens {
    /**
     * The narrowest row, at the default text size, that keeps the button beside the name. A
     * narrower one, or one with larger text, puts the button under the text.
     */
    public val sideBySideMinWidth: Dp = 306.dp

    /** The button, as tall as the avatar at the other end of the row. */
    internal val buttonHeight: Dp = EntryTokens.avatarSize

    /** The space between the text and the button under it. */
    public val stackGap: Dp = 4.dp
}
