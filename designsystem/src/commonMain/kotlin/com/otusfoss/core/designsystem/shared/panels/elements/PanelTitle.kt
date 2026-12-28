package com.otusfoss.core.designsystem.shared.panels.elements

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * A page's title beside the control panel's chevron, such as "Settings" or a message's subject. It
 * fades out at the end of its last line where it does not fit into [maxLines].
 */
@Composable
public fun PanelTitle(
    text: String,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    val style =
        panelTextStyle().copy(
            fontSize = PanelTokens.titleSize,
            lineHeight = PanelTokens.titleLineHeight,
            fontWeight = FontWeight.SemiBold,
        )
    FadingText(AnnotatedString(text), modifier.semantics { heading() }, style, maxLines, onTextLayout = onTextLayout)
}
