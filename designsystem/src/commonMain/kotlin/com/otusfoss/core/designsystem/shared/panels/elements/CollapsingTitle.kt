package com.otusfoss.core.designsystem.shared.panels.elements

import androidx.compose.animation.animateContentSize
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.util.lerp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens

/**
 * A [PanelTitle] of up to [maxLines] lines that closes to one line, fading out where it is cut, as
 * [collapse] goes from 0 to 1, such as a `PanelCollapse.progress`.
 * A change of [maxLines] animates.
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
                Modifier.clearAndSetSemantics {},
                LocalContentColor.current,
                PanelTokens.titleSize,
                FontWeight.SemiBold,
                PanelTokens.titleLineHeight,
            )
        },
        modifier,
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
