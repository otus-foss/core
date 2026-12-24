package com.otusfoss.core.designsystem.theme.tokens.rows

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** The text of a detail row. Its height and label column are those of a form, see FormTokens. */
internal object DetailRowTokens {
    val textLineHeight: TextUnit = 22.sp

    /** Above and below a text that wraps, which makes its row taller. */
    val textPadding: Dp = 8.dp
}
