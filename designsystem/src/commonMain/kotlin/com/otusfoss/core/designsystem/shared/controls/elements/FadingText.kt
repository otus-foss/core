package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * [text] that fades out while it does not fit into [maxLines]. It fades at the right edge. A single
 * line that would lose its start there, such as a Hebrew title, keeps it and fades at the left edge.
 */
@Composable
internal fun FadingText(
    text: String,
    modifier: Modifier,
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight = FontWeight.Normal,
    lineHeight: TextUnit = TextUnit.Unspecified,
    maxLines: Int = 1,
) {
    var clipped by remember(text) { mutableStateOf(false) }
    var startCutWidth by remember(text) { mutableStateOf<Float?>(null) }
    val startCut = startCutWidth
    Text(
        text,
        if (startCut == null) modifier.fadeRight(clipped) else modifier.fadeLeft(startCut),
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        lineHeight = lineHeight,
        style = panelTextStyle(),
        maxLines = maxLines,
        softWrap = maxLines > 1,
        // A shifted line must not be clipped to where it was laid out; fadeLeft clips it.
        overflow = if (startCut == null) TextOverflow.Clip else TextOverflow.Visible,
        onTextLayout = {
            clipped = it.hasVisualOverflow
            startCutWidth = if (maxLines == 1) it.widthWithStartCut() else null
        },
    )
}

/**
 * The width of a line whose first character lies past the right edge of its box, else null. The
 * character's own place decides, since the paragraph's direction follows the layout, not the text.
 */
private fun TextLayoutResult.widthWithStartCut(): Float? =
    multiParagraph.width.takeIf { didOverflowWidth && getBoundingBox(0).right > size.width }
