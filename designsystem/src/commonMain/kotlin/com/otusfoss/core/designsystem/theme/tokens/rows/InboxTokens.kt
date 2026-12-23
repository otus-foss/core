package com.otusfoss.core.designsystem.theme.tokens.rows

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

public object InboxTokens {
    public val pageInset: Dp = 8.dp
    public val rowPadding: Dp = 8.dp
    public val metadataSize: TextUnit = 12.sp

    // The compact two-line row; see CompactContentRow.
    public val compactAvatarSize: Dp = EntryTokens.avatarSize
    public val lineGap: Dp = 3.dp
    public val markGap: Dp = 4.dp
    public val compactTitleSize: TextUnit = 16.sp
    public val compactTitleLineHeight: TextUnit = 22.sp
    public val compactLineSize: TextUnit = 14.sp
    public val compactLineHeight: TextUnit = 20.sp
    public val compactDateSize: TextUnit = 13.sp
    public val moreFoldersSize: TextUnit = 11.sp

    /** What the second line's text keeps, at normal text size, before marks or a quick use make room. */
    public val leastLineWidth: Dp = 44.dp

    /** Below a strip above the first row, on top of the list's own gap. */
    public val stripGap: Dp = 10.dp

    // MailboxQuickUse, as tall as a row's second line so the row keeps its height.
    public val quickUseHeight: Dp = 20.dp
    public val quickUsePadding: Dp = 8.dp
    public val quickUseTextSize: TextUnit = 12.sp
}
