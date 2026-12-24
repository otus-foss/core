package com.otusfoss.core.designsystem.theme.tokens.overlays

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

public object SheetTokens {
    /** Lines up with the text of a page. */
    public val inset: Dp = PageTokens.pageInset + PageTokens.textInset
    public val gap: Dp = 12.dp
    public val radius: Dp = CornerTokens.page
    public val rowRadius: Dp = CornerTokens.row
    public val maxWidth: Dp = 560.dp
    public val rowHeight: Dp = 64.dp

    /** A row with a title over one line of preview. */
    public val previewRowHeight: Dp = 68.dp

    /** Above and below a two-line selection row's text. */
    public val rowPadding: Dp = 8.dp
    public val titleSize: TextUnit = TypeScale.title
    public val detailSize: TextUnit = TypeScale.label

    /** Above a field's label and below its box. */
    public val fieldTop: Dp = 4.dp
    public val fieldBottom: Dp = 8.dp

    /** A form field of several lines: its height while its text is short, and the inset above and below the text. */
    public val multilineHeight: Dp = 120.dp
    public val multilinePadding: Dp = 17.dp

    /** Between the sheet's edge and an icon button that ends its header or a row, so the icons line up. */
    public val headerIconInset: Dp = 8.dp

    /** The most a page blurs halfway through changing to another page of the sheet. */
    public val pageBlur: Dp = 6.dp
    public const val HEIGHT_FRACTION: Float = 0.88f
    public const val SCRIM_ALPHA: Float = 0.65f
}
