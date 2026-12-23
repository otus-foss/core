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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * [text] that fades out at the end of its last line while it does not fit into [maxLines]. With [wholeWords],
 * a text that would have to break inside a word takes one line and fades instead. [style] sets what the
 * other parameters leave open, for text that takes its look from its surroundings.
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
) {
    var cut by remember(text) { mutableStateOf<Cut?>(null) }
    var broke by remember(text, maxLines) { mutableStateOf(false) }
    val lines = if (broke) 1 else maxLines
    Text(
        text,
        modifier.fadeCut(cut),
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        lineHeight = lineHeight,
        style = style,
        maxLines = lines,
        softWrap = lines > 1,
        overflow = TextOverflow.Clip,
        onTextLayout = {
            cut = it.cut()
            if (wholeWords && it.breaksAWord(text)) broke = true
        },
    )
}

/** Whether a line of this layout of [text] ends inside a word. */
private fun TextLayoutResult.breaksAWord(text: String): Boolean =
    (0 until lineCount - 1).any { line ->
        val end = getLineEnd(line)
        end in 1..<text.length && text[end - 1].isLetterOrDigit() && text[end].isLetterOrDigit()
    }
