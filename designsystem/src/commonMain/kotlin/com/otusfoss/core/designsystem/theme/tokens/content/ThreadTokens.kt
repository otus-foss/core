package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens

/** The earlier messages of a thread above a reply's action bar, and the sheet that lists them. */
internal object ThreadTokens {
    /** Up to this many messages show as rows; more fold into one summary row. */
    const val ROW_LIMIT: Int = 3

    /** The card above the bar: its corners, and the room over its first row and under its last. */
    val cardRadius: Dp = CornerTokens.surface
    val cardInset: Dp = Spacing.xs

    /** A row of the card: its height, its avatar, and the space before it. */
    val rowHeight: Dp = 48.dp
    val avatarSize: Dp = 28.dp
    val startInset: Dp = 13.dp

    /** The one row that stands for more messages, and the arrows at its end. */
    val summaryHeight: Dp = 52.dp
    val unfoldSize: Dp = 18.dp

    /** A message row in the sheet: its avatar. */
    val sheetAvatarSize: Dp = 40.dp
}
