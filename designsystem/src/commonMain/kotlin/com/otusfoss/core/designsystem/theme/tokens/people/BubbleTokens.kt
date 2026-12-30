package com.otusfoss.core.designsystem.theme.tokens.people

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing

/**
 * Faces packed around the largest one. The sizes go from those among a few people to those among
 * many, so two people fill a page as well as a crowd does.
 */
internal object BubbleTokens {
    val gap: Dp = Spacing.s

    /** Up to this many people, everyone has the sizes among a few. */
    const val FEW: Int = 2

    /** From this many people on, everyone has the sizes among many. */
    const val MANY: Int = 30

    val largestAmongFew: Dp = 168.dp
    val largestAmongMany: Dp = 124.dp
    val smallestAmongFew: Dp = 72.dp
    val smallestAmongMany: Dp = Sizes.touchTarget

    /** Everyone but the largest stays below this share of it, so it stands out even from an equal. */
    const val NEXT_LARGEST: Float = 0.72f

    /** Where the second bubble touches the first, in radians: below it, toward the end side. */
    const val SECOND_ANGLE: Float = 0.9f

    /** A step sideways counts this much more than one up or down, so a cluster is taller than wide. */
    const val SIDEWAYS_COST: Float = 1.12f

    /** The weights of the circles that stand in while the people load, picked so the largest is in the middle. */
    val loadingWeights: List<Int> = listOf(733, 147, 37, 24, 22, 20, 19, 18, 18, 12, 12, 11, 9)
}
