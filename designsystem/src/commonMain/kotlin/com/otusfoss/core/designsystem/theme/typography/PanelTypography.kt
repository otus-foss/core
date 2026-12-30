package com.otusfoss.core.designsystem.theme.typography

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.theme.colors.OtusColors

/** Body text in the theme's [AppFont]. */
@Composable
public fun panelTextStyle(): TextStyle {
    val family = fontFamily(LocalAppFont.current)
    val color = OtusColors.text1
    return remember(family, color) {
        TextStyle(
            fontFamily = family,
            fontSize = TypeScale.body,
            lineHeight = TypeScale.bodyLineHeight,
            color = color,
        )
    }
}

/**
 * [panelTextStyle] at [size], for short texts under each other where each line takes all of [line].
 * Compose cuts a text's first and last line to the font's height, which would pull them together.
 */
@Composable
internal fun wholeLineStyle(
    size: TextUnit,
    line: TextUnit,
): TextStyle = panelTextStyle().copy(fontSize = size).wholeLine(line)

/** This style with each line taking all of [line], also the first and the last. */
internal fun TextStyle.wholeLine(line: TextUnit): TextStyle = copy(lineHeight = line, lineHeightStyle = WholeLines)

private val WholeLines = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
