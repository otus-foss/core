package com.otusfoss.core.designsystem.theme.tokens.rows

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** A folder on the Folders settings page: its icon toggle, name, an optional second line, and a chevron. */
internal object FolderRowTokens {
    val minHeight: Dp = 56.dp
    val verticalPadding: Dp = 9.dp

    /** Each nesting level moves the icon and name this far toward the trailing edge. */
    val nestIndent: Dp = 36.dp
    val lineGap: Dp = 4.dp

    /** The avatar and its gap to the title at the head of an account's folders. */
    val accountAvatar: Dp = 36.dp
    val accountGap: Dp = 12.dp

    /** The trailing icons' 48 dp slots already keep them clear of the screen edge. */
    val endPadding: Dp = 0.dp
}
