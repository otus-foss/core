package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.controls.elements.spokenAsButton
import com.otusfoss.core.designsystem.shared.feedback.elements.loadingFill
import com.otusfoss.core.designsystem.shared.feedback.elements.loadingShapes
import com.otusfoss.core.designsystem.shared.people.elements.ArrivingAvatar
import com.otusfoss.core.designsystem.theme.tokens.people.BubbleTokens
import kotlin.math.ln

/**
 * [bubbles], given from the heaviest to the lightest, packed closely around the first one. The cluster
 * uses the width it is given and grows taller with more faces. Screen readers go through the faces in
 * the given order, not by where they ended up.
 */
@Composable
public fun AvatarBubbles(
    bubbles: List<AvatarBubble>,
    modifier: Modifier = Modifier,
) {
    val weights = bubbles.map { it.weight }
    BubbleCluster(weights, modifier.semantics { isTraversalGroup = true }) { index, size, place ->
        BubbleButton(bubbles[index], size, place.semantics { traversalIndex = index.toFloat() })
    }
}

/**
 * Gray circles in place of [AvatarBubbles] while the people load, packed the same way. They fade in, so
 * a fast load shows little of them. Screen readers hear "Loading".
 */
@Composable
public fun LoadingBubbles(modifier: Modifier = Modifier) {
    BubbleCluster(BubbleTokens.loadingWeights, modifier.loadingShapes()) { _, size, place ->
        Box(place.size(size).background(loadingFill, CircleShape))
    }
}

/**
 * How large [AvatarBubbles] draws each of [weights], given from the heaviest to the lightest. The sizes
 * follow the weights on a logarithmic scale, so one person's thousand does not shrink everyone else.
 */
public fun bubbleSizes(weights: List<Int>): List<Dp> {
    val crowd = ((weights.size - BubbleTokens.FEW) / CROWD_RANGE).coerceIn(0f, 1f)
    val largest = lerp(BubbleTokens.largestAmongFew, BubbleTokens.largestAmongMany, crowd)
    val smallest = lerp(BubbleTokens.smallestAmongFew, BubbleTokens.smallestAmongMany, crowd)
    val nextLargest = largest * BubbleTokens.NEXT_LARGEST
    val heaviest = scaled(weights.firstOrNull() ?: 1)
    return weights.mapIndexed { index, weight ->
        if (index == 0) largest else lerp(smallest, nextLargest, scaled(weight) / heaviest)
    }
}

/** Logarithmic, and above 0 for a weight of 1. */
private fun scaled(weight: Int): Float = ln(1f + weight)

/** Packs a circle for each of [weights] and draws it with [bubble], which gets its index, size, and place. */
@Composable
private fun BubbleCluster(
    weights: List<Int>,
    modifier: Modifier,
    bubble: @Composable (index: Int, size: Dp, place: Modifier) -> Unit,
) {
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        val circles =
            remember(weights, maxWidth) {
                val radii = bubbleSizes(weights).map { it.coerceAtMost(maxWidth).value / 2 }
                packCircles(radii, maxWidth.value, BubbleTokens.gap.value)
            }
        if (circles.isEmpty()) return@BoxWithConstraints
        val left = circles.minOf { it.x - it.radius }
        val top = circles.minOf { it.y - it.radius }
        val width = circles.maxOf { it.x + it.radius } - left
        val height = circles.maxOf { it.y + it.radius } - top
        Box(Modifier.size(width.dp, height.dp)) {
            circles.forEachIndexed { index, (x, y, radius) ->
                val place = Modifier.offset((x - radius - left).dp, (y - radius - top).dp)
                bubble(index, (radius * 2).dp, place)
            }
        }
    }
}

@Composable
private fun BubbleButton(
    bubble: AvatarBubble,
    size: Dp,
    modifier: Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    ArrivingAvatar(
        bubble.initials,
        bubble.image,
        size,
        modifier
            .spokenAsButton(bubble.label, bubble.onClick)
            .clip(CircleShape)
            .clickable(interactions, indication = null, onClick = bubble.onClick)
            .controlPressFeedback(interactions),
    )
}

private const val CROWD_RANGE = (BubbleTokens.MANY - BubbleTokens.FEW).toFloat()
