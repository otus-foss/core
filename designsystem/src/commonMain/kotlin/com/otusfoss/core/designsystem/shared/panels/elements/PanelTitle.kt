package com.otusfoss.core.designsystem.shared.panels.elements

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.otusfoss.core.designsystem.shared.controls.elements.fadeRight
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A page's title beside the control panel's chevron, such as "Settings" or a message's subject. A
 * title of one line that does not fit fades out at its end instead of ending in an ellipsis.
 */
@Composable
public fun PanelTitle(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    val oneLine = maxLines == 1
    var clipped by remember(text) { mutableStateOf(false) }
    Text(
        text,
        modifier.fadeRight(oneLine && clipped).semantics { heading() },
        style = panelTextStyle(),
        fontSize = PanelTokens.titleSize,
        lineHeight = PanelTokens.titleLineHeight,
        fontWeight = FontWeight.SemiBold,
        maxLines = maxLines,
        softWrap = !oneLine,
        overflow = if (oneLine) TextOverflow.Clip else TextOverflow.Ellipsis,
        onTextLayout = {
            clipped = it.hasVisualOverflow
            onTextLayout(it)
        },
    )
}
