package com.otusfoss.core.designsystem.theme.tokens.selection

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/** Rules: the small tag of a rule under a folder's name, a group of conditions, a rule's card, and Add rule. */
internal object RuleChipTokens {
    val tagHeight: Dp = 28.dp
    val tagPadding: Dp = 10.dp
    val tagGap: Dp = 6.dp

    /** The space inside a group of conditions, and corners that follow the chips in it. */
    val groupInset: Dp = 8.dp
    val groupRadius: Dp = Sizes.chipHeight / 2 + groupInset

    /** A rule's card: the space around its parts, and the column of "If" and "Then". */
    val cardPadding: Dp = 16.dp
    val cardPaddingVertical: Dp = 10.dp
    val cardColumn: Dp = 36.dp

    /** The lines of a card, the words and values in them, and the box around a value. */
    val lineHeight: Dp = 32.dp
    val lineGap: Dp = 6.dp
    val wordGap: Dp = 8.dp
    val valueHeight: Dp = 30.dp
    val valuePadding: Dp = 10.dp

    val addIconGap: Dp = 10.dp
}
