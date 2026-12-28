package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.referentialEqualityPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * [text] on one line or up to [maxLines], that fades out where it is cut. With [wholeWords], a text that
 * would have to break inside a word takes one line and fades instead. [style] sets what the other
 * parameters leave open, for text that takes its look from its surroundings. With [keepsEnd], one
 * line that is too long shows its end and fades at its start.
 */
@Composable
internal fun FadingText(
    text: String,
    modifier: Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = 1,
    wholeWords: Boolean = false,
    style: TextStyle = panelTextStyle(),
    keepsEnd: Boolean = false,
) {
    // A line break would end the visible line early, with no sign of what follows it.
    val flowing = remember(text) { AnnotatedString(text.lineSequence().joinToString(" ")) }
    val changes = TextStyle(color, fontSize, fontWeight, lineHeight = lineHeight)
    var broke by remember(text, maxLines) { mutableStateOf(false) }
    FadingText(flowing, modifier, style.merge(changes), if (broke) 1 else maxLines, keepsEnd) {
        if (wholeWords && it.breaksAWord()) broke = true
    }
}

/**
 * [text] that fades out at its end while it does not fit into [maxLines], and always shows its
 * start. It reads in its [ownDirection], so a Hebrew subject in an English app fades on the left.
 */
@Composable
internal fun FadingText(
    text: AnnotatedString,
    modifier: Modifier,
    style: TextStyle,
    maxLines: Int = 1,
    keepsEnd: Boolean = false,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null, referentialEqualityPolicy()) }
    Text(
        text,
        modifier.fadeHidden(keepsEnd) { layout },
        style = style.ownDirection(),
        maxLines = maxLines,
        softWrap = maxLines > 1,
        overflow = TextOverflow.Visible,
        onTextLayout = {
            layout = it
            onTextLayout(it)
        },
    )
}

/**
 * This style for a text that itself decides which way it reads, so an English date or a code reads
 * left to right in any language. The layout decides the side it stands on.
 */
@Composable
internal fun TextStyle.ownDirection(): TextStyle {
    val start = if (LocalLayoutDirection.current == LayoutDirection.Ltr) TextAlign.Left else TextAlign.Right
    return copy(textAlign = start, textDirection = TextDirection.ContentOrLtr)
}

/** Whether a line of this layout ends inside a word. */
internal fun TextLayoutResult.breaksAWord(): Boolean {
    val text = layoutInput.text
    return (0 until lineCount - 1).any { line ->
        val end = getLineEnd(line)
        end in 1..<text.length && text[end - 1].isLetterOrDigit() && text[end].isLetterOrDigit()
    }
}
