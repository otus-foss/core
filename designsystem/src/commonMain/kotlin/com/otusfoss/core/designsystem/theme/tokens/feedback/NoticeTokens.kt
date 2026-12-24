package com.otusfoss.core.designsystem.theme.tokens.feedback

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens

/** A notice card on a page: its corner, its insets, and its lines of text. */
internal object NoticeTokens {
    val radius: Dp = CornerTokens.large
    val inset: Dp = 16.dp
    val textStart: Dp = 12.dp
    val lineHeight: TextUnit = 20.sp

    /** Above and below the text; twice as much without an action, whose touch target sets the height. */
    val linePadding: Dp = 6.dp
    val actionInset: Dp = 8.dp
}
