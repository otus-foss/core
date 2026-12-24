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
    public val markGap: Dp = 6.dp

    /** Before what ends a line, such as the date. */
    public val endGap: Dp = 10.dp

    /** What a line's text keeps, at normal text size, before the end of the line goes under it. */
    internal val leastLineWidth: Dp = 44.dp

    /** From a line to an end that went under it, enough for a quick use, which is taller than its line. */
    internal val wrappedGap: Dp = 8.dp

    /** Below a strip above the first row, on top of the list's own gap. */
    public val stripGap: Dp = 10.dp

    // MailboxQuickUse, a little taller than a row's second line, which it overhangs.
    public val quickUseHeight: Dp = 24.dp
    public val quickUseStart: Dp = 8.dp
    public val quickUseEnd: Dp = 9.dp
    public val quickUseGap: Dp = 5.dp
    public val quickUseIconSize: Dp = 14.dp
    public val quickUseTextSize: TextUnit = 12.sp
}
