package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens

/** The [line] at which a text is cut, and whether it is cut [atLeft] rather than on the right. */
internal data class Cut(
    val line: Rect,
    val atLeft: Boolean,
)

/**
 * Where this layout cuts its text, at the end of its last line, or null while the text fits. A line that
 * does not wrap is laid out from the left and cut on the right, whatever its direction.
 */
internal fun TextLayoutResult.cut(): Cut? {
    if (!hasVisualOverflow) return null
    val last = lineCount - 1
    val right = getLineRight(last).coerceAtMost(size.width.toFloat())
    return Cut(
        Rect(getLineLeft(last), getLineTop(last), right, getLineBottom(last)),
        atLeft = last > 0 && getParagraphDirection(getLineStart(last)) == ResolvedTextDirection.Rtl,
    )
}

/** Fades the end of the line at [cut], in place of an ellipsis; a text that is not cut stays as it is. */
internal fun Modifier.fadeCut(cut: Cut?): Modifier =
    if (cut == null) {
        this
    } else {
        graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen).drawWithContent {
            drawContent()
            val line = cut.line
            val fade = ControlTokens.labelFade.toPx().coerceAtMost(line.width)
            drawRect(
                if (cut.atLeft) {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), line.left, line.left + fade)
                } else {
                    Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), line.right - fade, line.right)
                },
                line.topLeft,
                line.size,
                blendMode = BlendMode.DstIn,
            )
        }
    }
