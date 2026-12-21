package com.otusfoss.core.designsystem.shared.swipe.components

import androidx.compose.animation.core.animate
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed

/**
 * When a swipe that moved a surface toward closing closes it: once it moved [distance] pixels that
 * way, or was released faster than [fling] pixels a second that way. Sheets, panel sheets, and
 * toasts each pass their own direction and thresholds.
 */
internal class DismissRule(
    private val distance: Float,
    private val fling: Float = Float.POSITIVE_INFINITY,
) {
    /** Whether a release after moving [moved] pixels toward closing, at [velocity] that way, closes. */
    fun dismisses(
        moved: Float,
        velocity: Float,
    ): Boolean = moved > 0f && (moved >= distance || velocity > fling)
}

/** Moves a surface a swipe did not close from [from] back to rest at 0, reporting each frame. */
internal suspend fun settleBack(
    from: Float,
    motionScale: Float,
    onFrame: (Float) -> Unit,
) = slide(from, 0f, MotionCurve.Standard, motionScale, onFrame)

/** Moves a surface from [from] to [to] on [curve] at the speed of a panel, reporting each frame. */
internal suspend fun slide(
    from: Float,
    to: Float,
    curve: MotionCurve,
    motionScale: Float,
    onFrame: (Float) -> Unit,
) {
    animate(from, to, animationSpec = Motion.tween(MotionSpeed.Normal, curve, motionScale)) { value, _ ->
        onFrame(value)
    }
}
