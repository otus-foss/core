package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.ResolvedTextDirection.Rtl
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens

/**
 * Fades the end of a text's last line, in place of an ellipsis, while [layout] says that some of the
 * text is hidden. That is the right edge, or the left one for a line that reads from right to left.
 * The text draws with a visible overflow, which this clips. [layout] is read while drawing, so the
 * frame that measures a text already shows it right. With [keepsEnd], a line shows its end and fades
 * its start instead.
 */
internal fun Modifier.fadeHidden(
    keepsEnd: Boolean = false,
    layout: () -> TextLayoutResult?,
): Modifier =
    drawWithCache {
        val directions = LineDirections()
        onDrawWithContent {
            val text = layout()?.takeIf { it.hidesWords } ?: return@onDrawWithContent drawContent()
            val last = text.lineCount - 1
            // A line that does not wrap is as wide as its text and drawn from its left end, so it moves
            // until its right end shows where that is its start, or its end with [keepsEnd].
            val showsRight = (text.paragraphDirection(last) == Rtl) != keepsEnd
            val shift = if (showsRight) size.width - text.multiParagraph.width else 0f
            val canvas = drawContext.canvas
            canvas.saveLayer(size.toRect(), Paint())
            clipRect { translate(left = shift) { this@onDrawWithContent.drawContent() } }
            val fade = ControlTokens.labelFade.toPx().coerceAtMost(size.width)
            val top = if (last == 0) 0f else text.getLineTop(last)
            if ((directions.ofLastLine(text) == Rtl) != keepsEnd) {
                val end = (text.getLineLeft(last) + shift).coerceAtLeast(0f)
                fadeLine(top, opaque = end + fade, clear = end)
            } else {
                val end = text.getLineRight(last).coerceAtMost(size.width)
                fadeLine(top, opaque = end - fade, clear = end)
            }
            canvas.restore()
        }
    }

/** A box lower than its line, such as a small pill, hides no words. */
private val TextLayoutResult.hidesWords: Boolean
    get() = didOverflowWidth || multiParagraph.didExceedMaxLines

private fun TextLayoutResult.paragraphDirection(line: Int) = getParagraphDirection(getLineStart(line))

/** Which way the last line ends, looked up once a layout: a line can hide thousands of characters. */
private class LineDirections {
    private var known: Pair<TextLayoutResult, ResolvedTextDirection>? = null

    fun ofLastLine(text: TextLayoutResult): ResolvedTextDirection {
        val (_, direction) =
            known?.takeIf { it.first === text }
                ?: (text to text.lineDirection(text.lineCount - 1)).also { known = it }
        return direction
    }
}

/**
 * Which way [line] ends: as its words read when they all read one way, such as the English last line
 * of a Hebrew text, and else as its paragraph does.
 */
private fun TextLayoutResult.lineDirection(line: Int): ResolvedTextDirection {
    val words =
        (getLineStart(line) until getLineEnd(line))
            .asSequence()
            .filter { layoutInput.text[it].isLetterOrDigit() }
            .map(::getBidiRunDirection)
    return words.firstOrNull()?.takeIf { first -> words.all { it == first } } ?: paragraphDirection(line)
}

/** Fades what is drawn below [top] from [opaque] to nothing at [clear], both x positions. */
private fun ContentDrawScope.fadeLine(
    top: Float,
    opaque: Float,
    clear: Float,
) = drawRect(
    Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), startX = opaque, endX = clear),
    topLeft = Offset(0f, top),
    size = Size(size.width, (size.height - top).coerceAtLeast(0f)),
    blendMode = BlendMode.DstIn,
)
