package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** The cards that show a link's address in its sheets. */
internal object LinkTokens {
    val cardInset: Dp = Spacing.xl
    val cardPadding: Dp = Spacing.l
    val cardGap: Dp = 8.dp

    val labelGap: Dp = 2.dp
    val labelSize: TextUnit = TypeScale.label
    val labelLineHeight: TextUnit = 20.sp

    /** Looser than body text, since an address wraps in the middle of its words. */
    val addressLineHeight: TextUnit = 24.sp
}
