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

/** [text] in the panels' style, on one line or up to [maxLines], that fades out where it is cut. */
@Composable
internal fun FadingText(
    text: String,
    modifier: Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = 1,
) {
    // A line break would end the visible line early, with no sign of what follows it.
    val flowing = remember(text) { AnnotatedString(text.lineSequence().joinToString(" ")) }
    val changes = TextStyle(color, fontSize, fontWeight, lineHeight = lineHeight)
    FadingText(flowing, modifier, panelTextStyle().merge(changes), maxLines)
}

/**
 * [text] that fades out at its end while it does not fit into [maxLines], and always shows its
 * start. The text itself decides which way it reads, so a Hebrew subject in an English app fades on
 * the left, and a code reads left to right in any language. The layout decides the side it stands on.
 */
@Composable
internal fun FadingText(
    text: AnnotatedString,
    modifier: Modifier,
    style: TextStyle,
    maxLines: Int = 1,
) {
    var layout by remember { mutableStateOf<TextLayoutResult?>(null, referentialEqualityPolicy()) }
    val start = if (LocalLayoutDirection.current == LayoutDirection.Ltr) TextAlign.Left else TextAlign.Right
    Text(
        text,
        modifier.fadeHidden { layout },
        style = style.copy(textAlign = start, textDirection = TextDirection.ContentOrLtr),
        maxLines = maxLines,
        softWrap = maxLines > 1,
        overflow = TextOverflow.Visible,
        onTextLayout = { layout = it },
    )
}
