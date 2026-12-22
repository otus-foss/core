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
import com.otusfoss.core.designsystem.shared.controls.elements.Cut
import com.otusfoss.core.designsystem.shared.controls.elements.cut
import com.otusfoss.core.designsystem.shared.controls.elements.fadeCut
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
    var cut by remember(text) { mutableStateOf<Cut?>(null) }
    Text(
        text,
        modifier.semantics { heading() }.fadeCut(cut),
        style = panelTextStyle(),
        fontSize = PanelTokens.titleSize,
        lineHeight = PanelTokens.titleLineHeight,
        fontWeight = FontWeight.SemiBold,
        maxLines = maxLines,
        softWrap = maxLines > 1,
        overflow = TextOverflow.Clip,
        onTextLayout = {
            cut = it.cut()
            onTextLayout(it)
        },
    )
}
