package com.otusfoss.core.designsystem.theme.tokens.selection

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens

/** Sizes of the filter panel that opens out of the inbox's control panel. */
public object FilterTokens {
    public val chipGap: Dp = 8.dp
    public val sectionGap: Dp = 20.dp

    /** Between a section's label and its chips. */
    public val labelGap: Dp = 8.dp
    public val labelLineHeight: TextUnit = 20.sp
    public val bodyInset: Dp = SheetTokens.inset
    public val footerPadding: Dp = 12.dp
    public val folderRowHeight: Dp = 48.dp
    public val folderIndent: Dp = Spacing.indent

    /** The chevron after a folder's name, sized to its 16 sp text. */
    internal val folderChevronSize: Dp = 16.dp

    /** How many levels a folder tree indents; deeper folders line up with the last level. */
    public const val FOLDER_MAX_DEPTH: Int = 5

    /** A row that opens a filter page, and how far a group of them reaches into the gaps. */
    public val valueRowHeight: Dp = 56.dp
    public val valueRowGap: Dp = 14.dp
    public val valueIconSize: Dp = 22.dp
    public val chevronSize: Dp = 18.dp
    public val rowsOverhang: Dp = 8.dp

    /** The card of the From and To lines, and a line in it. */
    public val cardRadius: Dp = CornerTokens.row
    public val cardLineHeight: Dp = 52.dp
    internal val cardInset: Dp = Spacing.xl
    internal val cardLabelWidth: Dp = 42.dp

    /** How far each folder in a pill's stack overlaps the one before it. */
    public val folderStackOverlap: Dp = 8.dp
    public const val FOLDER_STACK_LIMIT: Int = 3

    /** How far the panel keeps from the window's top and bottom edges. */
    public val screenInset: Dp = Spacing.gutter
}
