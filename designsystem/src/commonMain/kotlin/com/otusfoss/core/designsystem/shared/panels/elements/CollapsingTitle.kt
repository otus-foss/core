package com.otusfoss.core.designsystem.shared.panels.elements

import androidx.compose.animation.animateContentSize
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens

/**
 * A [PanelTitle] of up to [maxLines] lines that closes to one line, fading out where it is cut, as
 * [collapse] goes from 0 to 1, such as a `PanelCollapse.progress`.
 * A change of [maxLines] animates. Screen readers hear the whole [text] as a heading however far it
 * is closed, with what [modifier] makes it do.
 */
@Composable
public fun CollapsingTitle(
    text: String,
    collapse: () -> Float,
    modifier: Modifier = Modifier,
    maxLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    Layout(
        content = {
            PanelTitle(text, Modifier.animateContentSize(motionTween()), maxLines, onTextLayout)
            FadingText(
                text,
                Modifier,
                LocalContentColor.current,
                PanelTokens.titleSize,
                FontWeight.SemiBold,
                PanelTokens.titleLineHeight,
            )
        },
        // One node for both drawn copies, which leave the layout in turn.
        modifier.clearAndSetSemantics {
            this.text = AnnotatedString(text)
            heading()
        },
    ) { (full, line), constraints ->
        val opened = full.measure(constraints)
        val closed = line.measure(constraints)
        val progress = collapse()
        // A title that fits one line is the same either way, so it stays instead of fading into itself.
        val shown = if (opened.height > closed.height) progress else 0f
        layout(opened.width.coerceAtLeast(closed.width), lerp(opened.height, closed.height, shown)) {
            // Both start with the same words, so the opened title fades late and they never thin out.
            if (shown < 1f) opened.placeWithLayer(0, 0) { alpha = 1f - shown * shown }
            if (shown > 0f) closed.placeWithLayer(0, 0) { alpha = shown }
        }
    }
}
