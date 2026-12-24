package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** Who a mail is from and went to, and where it is, on the panel over it. */
internal object MailDetailsTokens {
    /** Above and below a line of chips, and between two chips of it, also from one line to the next. */
    val padding: Dp = Spacing.s
    val gap: Dp = 8.dp

    /** A person's chip: its avatar and corner, the room at its ends, and the gap after the avatar. */
    val chipAvatarSize: Dp = 22.dp
    val chipRadius: Dp = CornerTokens.chip
    val chipStart: Dp = 7.dp
    val chipEnd: Dp = Spacing.l
    val chipGap: Dp = 8.dp

    /** The line of a detail without a chip, such as the sender's domain. */
    val lineHeight: Dp = 44.dp
    val labelSize: TextUnit = TypeScale.label

    /** The folders' line, the gaps between two folders and to the add button, and a symbol beside its name. */
    val foldersHeight: Dp = 58.dp
    val markGap: Dp = 14.dp
    val markIconSize: Dp = 18.dp
    val markIconGap: Dp = Spacing.s

    val textSize: TextUnit = TypeScale.body
    val textLineHeight: TextUnit = 22.sp

    /** A mail in More from a sender, one in a list without previews, and the gap before its date. */
    val mailHeight: Dp = 56.dp
    val plainMailHeight: Dp = 52.dp
    val mailGap: Dp = Spacing.l
}
