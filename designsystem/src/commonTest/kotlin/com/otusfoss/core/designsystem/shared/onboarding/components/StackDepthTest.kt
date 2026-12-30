package com.otusfoss.core.designsystem.shared.onboarding.components

import kotlin.test.Test
import kotlin.test.assertEquals

class StackDepthTest {
    @Test
    fun theNewestIsInFrontAndOlderOnesLieBehindIt() {
        assertDepths(arrived = 0f, 0f, 3f, 2f, 1f)
        assertDepths(arrived = 1f, 1f, 0f, 3f, 2f)
    }

    @Test
    fun theNextOneDropsInWhileTheOthersStepBack() {
        assertDepths(arrived = 0.25f, 0.25f, -0.75f, 2.25f, 1.25f)
    }

    @Test
    fun theStartCountsUpToTheFirstOne() {
        assertDepths(arrived = -2f, 2f, 1f, 0f, 3f)
    }

    @Test
    fun theyComeAroundAgain() {
        assertDepths(arrived = 8f, 0f, 3f, 2f, 1f)
    }

    private fun assertDepths(
        arrived: Float,
        vararg expected: Float,
    ) = expected.forEachIndexed { index, depth ->
        assertEquals(depth, stackDepth(arrived, index, expected.size), absoluteTolerance = 0.001f)
    }
}
