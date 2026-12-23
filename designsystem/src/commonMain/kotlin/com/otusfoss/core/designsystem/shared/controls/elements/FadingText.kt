package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/** [text] that fades out at its right edge while it does not fit into [maxLines]. */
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
    var clipped by remember(text) { mutableStateOf(false) }
    Text(
        text,
        modifier.fadeRight(clipped),
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        lineHeight = lineHeight,
        style = panelTextStyle(),
        maxLines = maxLines,
        softWrap = maxLines > 1,
        overflow = TextOverflow.Clip,
        onTextLayout = { clipped = it.hasVisualOverflow },
    )
}
