package com.otusfoss.core.designsystem.theme.tokens.rows

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The bars that hold a list's place while it loads. */
internal object LoadingRowTokens {
    val titleHeight: Dp = 14.dp
    val detailHeight: Dp = 12.dp
    val barRadius: Dp = 6.dp
    val lineGap: Dp = 8.dp

    /** How wide each row's title and detail bars are, one pair per row, so the list looks like text. */
    val rows: List<Pair<Dp, Dp>> =
        listOf(
            150.dp to 200.dp,
            120.dp to 180.dp,
            170.dp to 220.dp,
            110.dp to 170.dp,
            140.dp to 190.dp,
            160.dp to 210.dp,
            130.dp to 160.dp,
        )
}
