package com.otusfoss.core.designsystem.shared.people.components

import com.otusfoss.core.designsystem.theme.tokens.people.BubbleTokens
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sqrt

/**
 * Places a circle of each of [radii] in that order: the first in the middle, and each next one at the
 * free spot nearest the middle where it touches two others. Touching circles are [gap] apart. All stay
 * within [width], which the first is in the middle of, so what does not fit beside goes above and below.
 * No radius may be more than half of [width].
 */
internal fun packCircles(
    radii: List<Float>,
    width: Float,
    gap: Float,
): List<PackedCircle> = radii.fold(emptyList()) { placed, radius -> placed + Packing(placed, width, gap).next(radius) }

/** The circles [placed] so far, and where the next one goes. */
private class Packing(
    private val placed: List<PackedCircle>,
    private val width: Float,
    private val gap: Float,
) {
    fun next(radius: Float): PackedCircle =
        when (placed.size) {
            0 -> PackedCircle(x = 0f, y = 0f, radius)
            1 -> second(radius)
            else -> nearestFree(radius) ?: below(radius)
        }

    /** Beside and below the first circle, as far to the side as [width] allows. */
    private fun second(radius: Float): PackedCircle {
        val reach = placed.single().reach(radius)
        val x = (reach * cos(BubbleTokens.SECOND_ANGLE)).coerceAtMost(width / 2 - radius)
        return PackedCircle(x, sqrt(reach * reach - x * x), radius)
    }

    /** Asks whether a spot is free last, and only of one nearer than the best so far, as that is the slow part. */
    private fun nearestFree(radius: Float): PackedCircle? {
        var nearest: PackedCircle? = null
        for (first in placed.indices) {
            for (second in 0..<first) {
                nearest =
                    touching(placed[first], placed[second], radius).fold(nearest) { best, spot ->
                        if (fits(spot) && spot.isNearerThan(best) && isFree(spot)) spot else best
                    }
            }
        }
        return nearest
    }

    private fun fits(spot: PackedCircle): Boolean =
        spot.x + spot.radius <= width / 2 && spot.x - spot.radius >= -width / 2

    private fun PackedCircle.isNearerThan(other: PackedCircle?): Boolean =
        other == null || NearestFirst.compare(this, other) < 0

    /** The two spots where a circle of [radius] touches both [a] and [b], or none while they are too far apart. */
    private fun touching(
        a: PackedCircle,
        b: PackedCircle,
        radius: Float,
    ): List<PackedCircle> {
        val reachA = a.reach(radius)
        val reachB = b.reach(radius)
        if (a.isFartherThan(reachA + reachB, b)) return emptyList()
        val apart = hypot(b.x - a.x, b.y - a.y)
        // How far along the line from a to b the spots are, and how far to either side of it.
        val along = (reachA * reachA - reachB * reachB + apart * apart) / (2 * apart)
        val aside = sqrt((reachA * reachA - along * along).coerceAtLeast(0f))
        val dx = (b.x - a.x) / apart
        val dy = (b.y - a.y) / apart
        return listOf(aside, -aside)
            .map { PackedCircle(a.x + along * dx + it * dy, a.y + along * dy - it * dx, radius) }
    }

    private fun isFree(spot: PackedCircle): Boolean =
        placed.all { it.isFartherThan(it.reach(spot.radius) - ROUNDING, spot) }

    /** Compares squares, because most pairs end here and a square root costs more than the rest. */
    private fun PackedCircle.isFartherThan(
        distance: Float,
        other: PackedCircle,
    ): Boolean {
        val dx = other.x - x
        val dy = other.y - y
        return dx * dx + dy * dy > distance * distance
    }

    /** Under every other circle, for a width too narrow for two of them side by side. */
    private fun below(radius: Float): PackedCircle =
        PackedCircle(x = 0f, placed.maxOf { it.y + it.radius } + gap + radius, radius)

    /** How far from this circle's middle the middle of a touching circle of [radius] is. */
    private fun PackedCircle.reach(radius: Float): Float = this.radius + gap + radius
}

/** Spots equally near the middle go by their place, so the same circles always pack the same way. */
private val NearestFirst: Comparator<PackedCircle> =
    compareBy({ hypot(it.x * BubbleTokens.SIDEWAYS_COST, it.y) }, { it.y }, { it.x })

/** Two circles that touch may come out this much too close, as the numbers round. */
private const val ROUNDING = 0.01f
