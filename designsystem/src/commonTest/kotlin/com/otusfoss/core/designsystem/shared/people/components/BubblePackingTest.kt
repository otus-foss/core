package com.otusfoss.core.designsystem.shared.people.components

import kotlin.math.hypot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.measureTime

class BubblePackingTest {
    @Test
    fun noCirclesTouchAndEveryoneStaysWithinTheWidth() {
        for (people in listOf(1, 2, 3, 12, 30, 100, 200)) {
            for (width in listOf(150f, 336f, 800f)) {
                val circles = pack(people, width)
                assertEquals(people, circles.size)
                assertTrue(circles.gaps().all { it >= GAP - ROUNDING }, "$people people in $width overlap")
                assertTrue(
                    circles.all {
                        it.x + it.radius <= width / 2 + ROUNDING && it.x - it.radius >= -width / 2 - ROUNDING
                    },
                    "$people people leave $width",
                )
            }
        }
    }

    @Test
    fun theFirstIsInTheMiddleAndEachLaterOneTouchesTwoOthers() {
        val circles = pack(people = 30, width = 336f)
        assertEquals(PackedCircle(0f, 0f, radii(30).first()), circles.first())
        circles.drop(2).forEachIndexed { index, circle ->
            val touched = circles.take(index + 2).count { gap(it, circle) <= GAP + ROUNDING }
            assertTrue(touched >= 2, "circle ${index + 2} touches $touched")
        }
    }

    @Test
    fun theClusterGrowsAroundTheFirst() {
        val circles = pack(people = 100, width = 336f)
        val above = circles.minOf { it.y - it.radius }
        val below = circles.maxOf { it.y + it.radius }
        assertTrue(-above in below * 0.7f..below * 1.3f, "$above above and $below below")
    }

    @Test
    fun theSameCirclesPackTheSameWay() {
        assertEquals(pack(people = 100, width = 336f), pack(people = 100, width = 336f))
        // Equal circles leave many equally good spots.
        val equal = List(40) { 24f }
        assertEquals(packCircles(equal, 336f, GAP), packCircles(equal, 336f, GAP))
    }

    @Test
    fun aWidthForOneCircleStacksThem() {
        val circles = packCircles(listOf(50f, 40f, 40f, 40f), width = 100f, gap = GAP)
        assertTrue(circles.gaps().all { it >= GAP - ROUNDING })
        assertTrue(circles.all { it.x + it.radius <= 50f + ROUNDING && it.x - it.radius >= -50f - ROUNDING })
    }

    /** The fastest of a few runs, so a busy machine does not count against it. */
    @Test
    fun twoHundredPeoplePackQuickly() {
        val time = (1..5).minOf { measureTime { pack(people = 200, width = 336f) } }
        assertTrue(time < 200.milliseconds, "$time")
    }

    @Test
    fun sizesFallWithTheWeightAndNeverBelowATouchTarget() {
        for (people in listOf(2, 12, 30, 100)) {
            val sizes = bubbleSizes(contributions(people)).map { it.value }
            assertEquals(sizes.sortedDescending(), sizes)
            assertTrue(sizes.last() >= 48f, "${sizes.last()} for $people")
            assertTrue(sizes.first() > sizes[1])
        }
        assertEquals(emptyList(), bubbleSizes(emptyList()))
    }

    private fun pack(
        people: Int,
        width: Float,
    ) = packCircles(radii(people).map { it.coerceAtMost(width / 2) }, width, GAP)

    private fun radii(people: Int) = bubbleSizes(contributions(people)).map { it.value / 2 }

    private fun contributions(people: Int) = List(people) { 740 / (it + 1) + 1 }

    private fun List<PackedCircle>.gaps() = flatMapIndexed { index, circle -> drop(index + 1).map { gap(it, circle) } }

    private fun gap(
        a: PackedCircle,
        b: PackedCircle,
    ) = hypot(a.x - b.x, a.y - b.y) - a.radius - b.radius

    private companion object {
        const val GAP = 6f
        const val ROUNDING = 0.02f
    }
}
