package com.otusfoss.core.designsystem.theme.tokens.content

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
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

    internal val shipmentCopySize: Dp = 18.dp

    /** The earlier updates of a parcel the card lists before it folds the rest into one row. */
    internal const val SHIPMENT_UPDATE_ROWS: Int = 3
    internal val shipmentUpdateHeight: Dp = 32.dp

    /**
     * A row of the message history, which fits two lines of text, the inset it adds to a message row's
     * own, its avatar, and the space under the last row.
     */
    internal val historyRowHeight: Dp = 64.dp
    internal val historyInset: Dp = Spacing.xs
    internal val historyAvatarSize: Dp = 36.dp
    internal val historyBottom: Dp = 8.dp

    /** A file row in the open card of files, its insets, its thumbnail tile, and the row with Save all. */
    public val fileRowHeight: Dp = 60.dp
    public val fileTileSize: Dp = 40.dp
    internal val fileStart: Dp = 14.dp
    internal val fileEnd: Dp = 4.dp
    internal val fileGap: Dp = 12.dp
    internal val fileDetailSize: TextUnit = 13.sp
    internal val fileDetailLineHeight: TextUnit = 18.sp
    public val saveAllHeight: Dp = 52.dp

    /** From the count of files to their size, in the heading of a panel's file list. */
    internal val summaryGap: Dp = 8.dp

    /**
     * The card above a mail's text: its margins, which also keep it from the header, its corner, and
     * the height, insets, symbol, and title of the item in it. A button sits closer to the card's end
     * than a chevron does.
     */
    public val itemMargin: Dp = Spacing.l
    internal val itemRadius: Dp = 24.dp
    public val itemHeight: Dp = 60.dp
    internal val itemStart: Dp = 16.dp
    internal val itemEnd: Dp = 18.dp
    internal val itemButtonEnd: Dp = 12.dp
    internal val itemGap: Dp = 14.dp

    /** From the words to a button, whose own shape sets it apart. */
    internal val itemButtonGap: Dp = Spacing.s

    /** The least room over and under an item's words, which large text makes taller than the item. */
    internal val itemTextMargin: Dp = 8.dp
    internal val itemIconSize: Dp = 22.dp
    internal val itemTitleSize: TextUnit = TypeScale.body
    internal val itemTitleLineHeight: TextUnit = 22.sp

    /**
     * The row of words under the card: the gap between two, the inset that puts the first one's symbol
     * over the text, its symbol, and the width of an action at a word's end. A long name keeps
     * [wordYieldWidth] of its label before the row wraps.
     */
    internal val wordGap: Dp = 20.dp
    internal val wordRowInset: Dp = PageTokens.pageInset + PageTokens.textInset - wordGap / 2
    internal val wordIconSize: Dp = 18.dp
    internal val wordIconGap: Dp = 6.dp
    internal val wordActionWidth: Dp = 44.dp
    internal val wordYieldWidth: TextUnit = 96.sp

    /** The least room a card grown over the page gets. Where a short screen has less under it, it moves up. */
    public val grownRoom: Dp = 240.dp

    /** From the row of words to the mail's text, and from a card, or the header, to it. */
    public val textGapUnderWords: Dp = Spacing.xs
    public val textGapUnderCard: Dp = Spacing.xl

    /**
     * A banner, or the heading of a card: its height, the corner and inset of the surface it sits on,
     * and its text. A button at its end sits [lineEnd] in, so its corners stay concentric with the
     * surface's.
     */
    public val lineHeight: Dp = 48.dp
    public val lineRadius: Dp = lineHeight / 2
    public val lineStart: Dp = 16.dp
    public val lineEnd: Dp = 6.dp
    public val lineGap: Dp = 12.dp
    public val lineTextSize: TextUnit = 14.sp
    internal val lineTextLineHeight: TextUnit = 20.sp
    public val lineButtonHeight: Dp = 36.dp

    /** The text of a banner above a list, which shares the size and insets of a line. */
    public val bannerTextSize: TextUnit = 13.sp

    /**
     * The quote fold: its start border, how far in from the border's outer edge its text starts, the
     * smaller step of each deeper level, its text, and the author, date, and toggle around it.
     */
    public val quoteBorder: Dp = 3.dp
    public val quoteInset: Dp = 20.dp
    internal val deeperQuoteInset: Dp = 12.dp

    public val quoteTextSize: TextUnit = TypeScale.body
    internal val quoteLabelSize: TextUnit = TypeScale.label
    public val quoteLineHeight: TextUnit = 24.sp
    public const val QUOTE_FOLDED_LINES: Int = 3

    /** Where the fade over a folded quote starts, as a share of its height. */
    public const val QUOTE_FADE_START: Float = 0.3f

    public val quoteToggleIcon: Dp = 18.dp

    /** A quote's header, its author's avatar, and the gap between the header's parts and under it. */
    internal val quoteHeaderHeight: Dp = 32.dp
    internal val quoteAvatarSize: Dp = 24.dp
    public val quoteHeaderGap: Dp = 8.dp

    /** The chevron after a quote's date that shows the full date and time. */
    internal val quoteDateToggle: Dp = 16.dp

    /** In an HTML body: the space above the quote fold, and the initials size. */
    public val quoteGap: Dp = 16.dp
    public val quoteInitialsSize: TextUnit = TypeScale.badge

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
