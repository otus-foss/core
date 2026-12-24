package com.otusfoss.core.designsystem.theme.tokens.settings

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.CornerTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/** Flat settings rows: a title and description beside a control. */
internal object SettingTokens {
    val titleSize: TextUnit = TypeScale.body
    val titleLineHeight: TextUnit = 22.sp
    val descriptionSize: TextUnit = TypeScale.label
    val descriptionLineHeight: TextUnit = 20.sp
    val sectionTitleSize: TextUnit = TypeScale.title
    val sectionTitleLineHeight: TextUnit = TypeScale.titleLineHeight

    /**
     * Space above a section title, which stands 20 below the page's panel or the section before it
     * together with [PageTokens.rowGap][com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens.rowGap],
     * and between the title and the section's first row.
     */
    val sectionGap: Dp = 12.dp
    val sectionTitleGap: Dp = 8.dp

    /** The space between a section title and its info button. */
    val sectionLeadingGap: Dp = 12.dp
    val rowHeight: Dp = 60.dp
    val rowPadding: Dp = 10.dp
    val iconSize: Dp = 22.dp
    val chevronSize: Dp = 14.dp

    /** Between a color and the chevron after it. */
    val dotGap: Dp = 14.dp

    /**
     * One 22 sp line between these paddings fills
     * [Sizes.compactRowHeight][com.otusfoss.core.designsystem.theme.tokens.core.Sizes.compactRowHeight].
     */
    val compactRowPadding: Dp = 7.dp
    val rowGap: Dp = 16.dp
    val textGap: Dp = 1.dp
    val dividerWidth: Dp = 1.dp

    /** The heading above a group of search results: space above it, its label, and its icons. */
    val groupGap: Dp = 12.dp
    val groupLabelSize: TextUnit = 13.sp
    val groupIconSize: Dp = 18.dp
    val groupIconGap: Dp = 8.dp

    val valueRadius: Dp = CornerTokens.chip
    val valuePaddingHorizontal: Dp = 12.dp
    val valuePaddingVertical: Dp = 7.dp
    val valuePaddingSwatch: Dp = 8.dp
    val valueSwatchGap: Dp = 8.dp
    val valueMaxWidth: Dp = 180.dp

    /** A button at a row's end that acts, such as Remove. */
    val buttonPaddingHorizontal: Dp = 14.dp
    val buttonPaddingVertical: Dp = 10.dp

    val switchWidth: Dp = 50.dp
    val switchHeight: Dp = 30.dp
    val switchThumb: Dp = 24.dp
    val switchInset: Dp = 3.dp
}
