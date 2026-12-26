package com.otusfoss.core.designsystem.theme.motion

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MotionTest {
    @Test
    fun aLargerScaleShortensEveryDuration() {
        MotionSpeed.entries.forEach { speed ->
            assertEquals(Motion.millis(speed) / 2, Motion.millis(speed, scale = 2f), speed.name)
        }
        assertEquals(Motion.millis(MotionSpeed.Normal) * 2, Motion.millis(MotionSpeed.Normal, scale = 0.5f))
    }

    @Test
    fun durationsRoundToTheNearestMillisecond() {
        assertEquals(107, Motion.millis(MotionSpeed.Fast, scale = 1.5f), "160 / 1.5 = 106.67 rounds up")
        assertEquals(171, Motion.millis(MotionSpeed.Normal, scale = 1.4f), "240 / 1.4 = 171.43 rounds down")
    }

    @Test
    fun tweenUsesTheScaledDurationAndCurve() {
        val spec = Motion.tween<Float>(MotionSpeed.Fast, MotionCurve.Exit, scale = 2f)
        assertEquals(Motion.millis(MotionSpeed.Fast, scale = 2f), spec.durationMillis)
        assertEquals(MotionCurve.Exit.easing, spec.easing)
        assertEquals(0, spec.delay)
    }

    @Test
    fun aTweenAfterAnotherWaitsForItsScaledDuration() {
        val spec = Motion.tween<Float>(MotionSpeed.Fast, scale = 2f, after = MotionSpeed.Quick)
        assertEquals(Motion.millis(MotionSpeed.Quick, scale = 2f), spec.delay)
        assertEquals(Motion.millis(MotionSpeed.Fast, scale = 2f), spec.durationMillis)
    }

    @Test
    fun reversePlaysStandardBackward() {
        (0..20).map { it / 20f }.forEach { t ->
            val backward = 1f - MotionCurve.Standard.easing.transform(1f - t)
            assertEquals(backward, MotionCurve.Reverse.easing.transform(t), absoluteTolerance = 0.002f)
        }
    }

    @Test
    fun aScaleThatIsNotPositiveIsRejected() {
        assertFailsWith<IllegalArgumentException> { Motion.millis(MotionSpeed.Normal, scale = 0f) }
    }
}
