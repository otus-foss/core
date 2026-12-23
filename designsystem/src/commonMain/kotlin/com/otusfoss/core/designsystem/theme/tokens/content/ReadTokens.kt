package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * The read view: the strips above its action bar, the banner and quote fold in a message body,
 * and the sender details. Strips round like the action bar they sit on.
 */
public object ReadTokens {
    /** The closed attachment strip, and the header of the opened one. */
    public val attachmentHeight: Dp = 52.dp

    /** The small second line of a file or mail row. */
    public val detailSize: TextUnit = TypeScale.detail

    /** The folder names beside other text. */
    public val hintSize: TextUnit = 15.sp

    /** Between a parcel update and its date. */
    internal val dotsGap: Dp = 8.dp

    internal val shipmentCopySize: Dp = 14.dp

    /** The earlier updates of a parcel the card lists before it folds the rest into one row. */
    internal const val SHIPMENT_UPDATE_ROWS: Int = 3
    internal val shipmentUpdateHeight: Dp = 32.dp

    /** A row of the message history, which fits two lines of text. */
    public val historyRowHeight: Dp = 56.dp

    /** A file row in the opened attachment strip, and its thumbnail tile. */
    public val fileRowHeight: Dp = 60.dp
    public val fileTileSize: Dp = 40.dp

    /**
     * A line about the mail above its text: its height, the corner and inset of the surface it sits
     * on, and its text. A button at its end sits [lineEnd] in, so its corners stay concentric with the
     * surface's.
     */
    public val lineHeight: Dp = 48.dp
    public val lineRadius: Dp = lineHeight / 2
    public val lineStart: Dp = 16.dp
    public val lineEnd: Dp = 6.dp
    public val lineGap: Dp = 12.dp
    public val lineTextSize: TextUnit = 14.sp
    public val lineButtonHeight: Dp = 36.dp

    /** The text of a banner above a list, which shares the size and insets of a line. */
    public val bannerTextSize: TextUnit = 13.sp

    /** Of a line's title and of a detail under it: two fit the height of a line at the normal text size. */
    internal val lineTextHeight: TextUnit = 18.sp

    /** The narrowest line, at normal text size, whose text and button always share a row. */
    internal val lineBesideWidth: Dp = 260.dp

    /** The widest a line's detail gets, so its title keeps most of the room. */
    internal val lineDetailMaxWidth: Dp = 180.dp

    /** From an opened file row's save target to the surface's end, which puts its symbol under the chevron. */
    internal val lineSaveEnd: Dp = 4.dp

    /** The quote fold: its start border, the inset after it, and its text. */
    public val quoteBorder: Dp = 2.dp
    public val quoteInset: Dp = 12.dp

    public val quoteTextSize: TextUnit = 14.sp
    public val quoteLineHeight: TextUnit = 21.sp
    public const val QUOTE_FOLDED_LINES: Int = 3

    /** Where the fade over a folded quote starts, as a share of its height. */
    public const val QUOTE_FADE_START: Float = 0.3f

    public val quoteToggleIcon: Dp = 16.dp

    /** In an HTML body: the space above the quote fold, between its header and text, and the initials size. */
    public val quoteGap: Dp = 16.dp
    public val quoteHeaderGap: Dp = 8.dp
    public val quoteInitialsSize: TextUnit = 9.sp

    /** Space between the parts of a Read page: the header, the body, and the files under it. */
    public val partGap: Dp = Spacing.l

    /** A blocked remote image without a size of its own, its dashed border, corner, and mark. */
    public val placeholderHeight: Dp = 120.dp
    public val placeholderBorder: Dp = 2.dp
    public val placeholderRadius: Dp = CornerTokens.chip
    public val placeholderIcon: Dp = 24.dp

    /**
     * An image shown from the device while its download waits or after it failed: the gap around
     * and between its mark and the words that say which, and their size.
     */
    public val placeholderGap: Dp = Spacing.xs
    public val placeholderTextSize: TextUnit = TypeScale.detail
}
