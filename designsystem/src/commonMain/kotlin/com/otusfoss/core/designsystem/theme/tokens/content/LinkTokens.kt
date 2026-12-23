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

    /** Above a card's label, whose line has more room of its own than the address has. */
    val labelTop: Dp = 14.dp
    val labelGap: Dp = 5.dp
    val labelSize: TextUnit = TypeScale.detail
    val labelLineHeight: TextUnit = 15.sp

    /** Looser than body text, since an address wraps in the middle of its words. */
    val addressLineHeight: TextUnit = 22.sp

    /** Between a sheet's centered header, which has room of its own, and the first card. */
    val headerGap: Dp = 8.dp
}
