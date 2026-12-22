package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.VectorConverter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.constrainHeight
import com.otusfoss.core.designsystem.theme.motion.motionTween
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.max

/**
 * The [symbol] and [text] with the [button] at their end. Where they do not fit, the button gets as
 * narrow as its label before the text is cut. Where the text and button share less than
 * [StripTokens.besideWidth], measured at the user's text size, the button takes a line of its own
 * instead.
 *
 * A new height is eased into, and the symbol moves with it. Meanwhile the text stays where it will
 * end up under the top edge, and a button on its own line stays over the bottom edge, so neither
 * jumps. A [leaving] button takes no
 * room: it stays under the text while the space it had closes.
 */
@Composable
internal fun StripParts(
    symbol: @Composable () -> Unit,
    text: @Composable () -> Unit,
    button: @Composable () -> Unit,
    leaving: Boolean,
    modifier: Modifier = Modifier,
) {
    val easedHeight = rememberEasedHeight()
    val easedTextHeight = rememberEasedHeight()
    Layout(contents = listOf(symbol, text, button), modifier = modifier) { (symbols, texts, buttons), constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val gap = StripTokens.gap.roundToPx()
        val inset = Spacing.s.roundToPx()
        val mark = symbols.single().measure(loose)
        val start = mark.width + gap
        val width = (constraints.maxWidth - start).coerceAtLeast(0)
        val words = texts.single()
        val end = buttons.singleOrNull()
        val room = width - gap - words.maxIntrinsicWidth(Constraints.Infinity)
        val least = end?.minIntrinsicWidth(Constraints.Infinity)?.coerceAtMost(width) ?: 0
        val narrow = width.toDp() / fontScale.coerceAtLeast(1f) < StripTokens.besideWidth
        val stacked = end != null && room < least && narrow
        val pill = end?.measure(loose.copy(maxWidth = if (stacked) width else room.coerceIn(least, width)))
        val taken = if (stacked || pill == null) 0 else pill.width + gap
        val placed = words.measure(loose.copy(maxWidth = (width - taken).coerceAtLeast(0)))
        val lines = placed.height + inset * 2
        val kept = pill?.height.takeUnless { leaving } ?: 0
        val content = if (stacked) lines + kept else max(lines, kept)
        val target = constraints.constrainHeight(content)
        val height = easedHeight.toward(target)
        val textHeight = if (stacked && !leaving) lines else target
        val symbolRoom = easedTextHeight.toward(textHeight)
        layout(constraints.maxWidth, height) {
            mark.placeRelative(0, Alignment.CenterVertically.align(mark.height, symbolRoom))
            placed.placeRelative(start, Alignment.CenterVertically.align(placed.height, textHeight))
            pill?.placeRelative(
                constraints.maxWidth - pill.width,
                when {
                    !stacked -> Alignment.CenterVertically.align(pill.height, target)
                    leaving -> lines - inset
                    else -> height - pill.height - inset
                },
            )
        }
    }
}

@Composable
private fun rememberEasedHeight(): EasedHeight {
    val scope = rememberCoroutineScope()
    val spec = motionTween<Int>()
    return remember(scope, spec) { EasedHeight(scope, spec) }
}

/** A height that moves to each new one on [spec], read while measuring. The first is taken at once. */
private class EasedHeight(
    private val scope: CoroutineScope,
    private val spec: AnimationSpec<Int>,
) {
    private var height: Animatable<Int, AnimationVector1D>? = null

    fun toward(target: Int): Int {
        val moving = height ?: Animatable(target, Int.VectorConverter).also { height = it }
        if (moving.targetValue != target) scope.launch { moving.animateTo(target, spec) }
        return moving.value
    }
}
