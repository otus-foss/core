package com.otusfoss.core.designsystem.theme.tokens.people

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The sender of a message or a draft, in the Read header and the compose panel's Send-from pill:
 * its avatar, and the width past which its address fades out.
 */
public object SenderTokens {
    public val avatarSize: Dp = 28.dp
    public val labelMaxWidth: Dp = 180.dp

    /** The least width of a pill whose name gives way to what is beside it. It grows with the text. */
    public val pillMinWidth: TextUnit = 160.sp
}
