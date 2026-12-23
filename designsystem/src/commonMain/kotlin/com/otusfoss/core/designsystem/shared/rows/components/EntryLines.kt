package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/** The lines of an [EntryRow] below each other: an [EntryTitle], then [EntryDetail]s. */
@Composable
internal fun EntryLines(
    modifier: Modifier = Modifier,
    lines: @Composable ColumnScope.() -> Unit,
) = Column(modifier, Arrangement.spacedBy(EntryTokens.lineGap), content = lines)

/** The first line of an entry, such as a mail's subject. It fades out where it does not fit. */
@Composable
internal fun EntryTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = OtusColors.text1,
    weight: FontWeight = FontWeight.Normal,
) = FadingText(text, modifier, color, fontWeight = weight, style = entryTitleStyle())

/** A line under an [EntryTitle], such as who sent a mail. It fades out where it does not fit. */
@Composable
internal fun EntryDetail(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = OtusColors.text2,
    maxLines: Int = 1,
) = FadingText(text, modifier, color, maxLines = maxLines, style = entryDetailStyle())

@Composable
internal fun entryTitleStyle(): TextStyle =
    panelTextStyle().copy(
        fontSize = EntryTokens.titleSize,
        lineHeight = EntryTokens.titleLineHeight,
        lineHeightStyle = WholeLines,
    )

@Composable
internal fun entryDetailStyle(): TextStyle =
    panelTextStyle().copy(
        fontSize = EntryTokens.detailSize,
        lineHeight = EntryTokens.detailLineHeight,
        lineHeightStyle = WholeLines,
    )

/** Compose cuts a text's first and last line to the font's height, which would pull an entry's lines together. */
private val WholeLines = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
