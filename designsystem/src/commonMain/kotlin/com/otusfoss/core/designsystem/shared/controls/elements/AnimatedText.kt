package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.material.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed

/**
 * Replace a label with a clipped vertical slide and fade. Increasing order moves upward;
 * decreasing order moves downward. The caller supplies ordering, without calendar knowledge here.
 * Unchanged text does not animate. [LocalMotionScale] and the system animator scale set the pace.
 * A label as wide as its text takes on the new text's width at the same pace, so what stands beside it
 * slides along. It keeps to one line; see [FittingText].
 */
@Composable
internal fun AnimatedText(
    text: String,
    order: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    textAlign: TextAlign = TextAlign.Center,
) {
    val motionScale = LocalMotionScale.current
    AnimatedContent(
        targetState = OrderedLabel(text, order),
        modifier = modifier.clipToBounds().clearAndSetSemantics { this.text = AnnotatedString(text) },
        contentKey = { it.text },
        contentAlignment = if (textAlign == TextAlign.Start) Alignment.CenterStart else Alignment.Center,
        transitionSpec = {
            roll(if (targetState.order >= initialState.order) 1 else -1, motionScale) using
                SizeTransform(clip = false) { _, _ -> textEnterSpec(motionScale) }
        },
        label = "Text replacement",
    ) { label ->
        FittingText(label.text, style.copy(textAlign = textAlign))
    }
}

/** The new text slides in from below, or above for a [direction] of -1, as the old slides out. */
internal fun roll(
    direction: Int,
    motionScale: Float,
): ContentTransform =
    (slideInVertically(textEnterSpec(motionScale)) { direction * it } + fadeIn(textEnterSpec(motionScale)))
        .togetherWith(
            slideOutVertically(textExitSpec(motionScale)) { -direction * it } + fadeOut(textExitSpec(motionScale)),
        )

/** New text arrives at the normal speed. */
internal fun <T> textEnterSpec(motionScale: Float): TweenSpec<T> =
    Motion.tween(MotionSpeed.Normal, MotionCurve.Enter, motionScale)

/** Old text leaves faster than new text arrives, so the two overlap only briefly. */
internal fun <T> textExitSpec(motionScale: Float): TweenSpec<T> =
    Motion.tween(MotionSpeed.Fast, MotionCurve.Exit, motionScale)

private data class OrderedLabel(
    val text: String,
    val order: Int,
)
