package com.otusfoss.core.designsystem.theme.tokens.rows

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Captions over rows on a page, and the room above and below each. */
internal object CaptionTokens {
    val lineHeight: TextUnit = 20.sp

    /** Over a part of a long list, such as a letter. */
    val listTop: Dp = 12.dp
    val listBottom: Dp = 4.dp

    /** Over a group of rows, such as a contact's addresses. */
    val sectionTop: Dp = 14.dp
    val sectionBottom: Dp = 6.dp

    /** Over a control in a first-run step. */
    val stepBottom: Dp = 4.dp
}
