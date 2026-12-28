package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.InfiniteAnimationPolicy
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import kotlinx.coroutines.delay

/** How many notifications show under the front one. */
private const val CARDS_BEHIND = 2

/** How many notifications arrive one after the other as the stack appears. */
private const val START_ARRIVALS = 2

/** A made-up notification for a [NotificationStack]. */
public class ExampleNotification(
    public val title: String,
    public val text: String,
)

/**
 * A picture of the app's notifications for a first run, each with the app's [icon]. Two drop in from
 * the top as it appears, then the next one every ten seconds, around and around. The first of
 * [notifications] is the one that rests on top after the start, and stays there with animations off.
 * Needs at least four, so that one can leave the back unseen before it drops in again. They are only
 * examples, so screen readers skip them.
 */
@Composable
public fun NotificationStack(
    notifications: List<ExampleNotification>,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    require(notifications.size > CARDS_BEHIND + 1) { "Too few notifications: ${notifications.size}" }
    val arrived = rememberArrivals()
    val shape = SmoothCornerShape(SheetTokens.radius)
    Box(
        modifier
            .fillMaxWidth()
            .clearAndSetSemantics {}
            .padding(horizontal = OnboardingTokens.stackPadding, vertical = OnboardingTokens.stackRoom)
            // The cards behind hang out below the front one, and the stack is centered as a whole.
            .padding(bottom = OnboardingTokens.stackStep * CARDS_BEHIND),
        contentAlignment = Alignment.Center,
    ) {
        // Every card is as tall as the tallest, so the stack keeps its height whichever is in front.
        Box(Modifier.widthIn(max = OnboardingTokens.stackMaxWidth).height(IntrinsicSize.Max)) {
            notifications.forEachIndexed { index, notification ->
                val depth = { stackDepth(arrived.value, index, notifications.size) }
                NotificationCard(notification, Modifier.atDepth(depth).cardFill(shape, depth), icon)
            }
        }
    }
}

/** Counts the notifications that have arrived, with the one on its way in as a fraction. */
@Composable
private fun rememberArrivals(): Animatable<Float, *> {
    val motionScale = LocalMotionScale.current
    val arrived = remember { Animatable(0f) }
    LaunchedEffect(motionScale) {
        if (motionScale.isInfinite()) {
            arrived.snapTo(0f)
            return@LaunchedEffect
        }
        val drop = Motion.tween<Float>(MotionSpeed.Relaxed, MotionCurve.Enter, motionScale)
        val system = coroutineContext[MotionDurationScale]

        // Tests and other hosts that stop endless animations can stop the arrivals this way.
        suspend fun arrive() {
            arrived.snapTo(-START_ARRIVALS.toFloat())
            // Android's switch for animations ends each drop at once but leaves the waits, so it is read here.
            while (system?.scaleFactor != 0f) {
                delay(if (arrived.value < 0f) Motion.NOTIFICATION_START_MILLIS else Motion.NOTIFICATION_STAY_MILLIS)
                arrived.animateTo(arrived.targetValue + 1, drop)
            }
            arrived.snapTo(0f)
        }
        coroutineContext[InfiniteAnimationPolicy]?.onInfiniteOperation { arrive() } ?: arrive()
    }
    return arrived
}

/**
 * How many cards lie in front of the one at [index] of [count] once [arrived] have come in. From -1
 * to 0 it is dropping in from the top.
 */
internal fun stackDepth(
    arrived: Float,
    index: Int,
    count: Int,
): Float {
    val depth = (arrived - index).mod(count.toFloat())
    return if (depth > count - 1) depth - count else depth
}

@Composable
private fun NotificationCard(
    notification: ExampleNotification,
    modifier: Modifier,
    icon: @Composable () -> Unit,
) {
    Row(
        modifier.fillMaxSize().padding(OnboardingTokens.cardPadding),
        horizontalArrangement = Arrangement.spacedBy(Spacing.l),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Column {
            Text(notification.title, fontWeight = FontWeight.SemiBold)
            Text(notification.text, color = OtusColors.text2, fontSize = TypeScale.label)
        }
    }
}

/**
 * Places a card by its [depth]: fading in from above while it drops in, then narrower and lower the
 * further back it is, and gone past the last one that shows.
 */
private fun Modifier.atDepth(depth: () -> Float): Modifier =
    layout { measurable, constraints ->
        val card = measurable.measure(constraints)
        layout(card.width, card.height) {
            card.placeWithLayer(0, 0, zIndex = -depth()) {
                val back = depth().coerceAtLeast(0f)
                val coming = depth().coerceAtMost(0f)
                translationY = coming * OnboardingTokens.stackRoom.toPx() + back * OnboardingTokens.stackStep.toPx()
                transformOrigin = TransformOrigin(pivotFractionX = 0.5f, pivotFractionY = 1f)
                scaleX = 1f - 2 * back * OnboardingTokens.stackInset.toPx() / size.width
                scaleY = scaleX
                alpha = if (coming < 0f) 1f + coming else (CARDS_BEHIND + 1 - back).coerceIn(0f, 1f)
            }
        }
    }

/** Fills a card, fainter the further back its [depth] is, with a line that sets it off from the one behind. */
private fun Modifier.cardFill(
    shape: Shape,
    depth: () -> Float,
): Modifier =
    drawBehind {
        val card = shape.createOutline(size, layoutDirection, this)
        val fade = OnboardingTokens.STACK_FADE * depth().coerceIn(0f, CARDS_BEHIND.toFloat()) / CARDS_BEHIND
        drawOutline(card, lerp(OtusColors.bgLight, OtusColors.bgRegular, fade))
        drawOutline(card, OtusColors.bgRegular, style = Stroke(Sizes.borderWidth.toPx()))
    }
