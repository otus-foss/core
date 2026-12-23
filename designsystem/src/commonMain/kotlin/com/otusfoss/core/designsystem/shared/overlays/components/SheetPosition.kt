package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.animation.core.animate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.otusfoss.core.designsystem.shared.swipe.components.DismissRule
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.tokens.overlays.ChoiceSheetTokens
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.job

/**
 * How far the sheet is pushed below its resting place: 1 is fully hidden, 0 fully shown.
 * [motionScale] is the [com.otusfoss.core.designsystem.theme.motion.LocalMotionScale] of the sheet that owns it.
 */
internal class SheetPosition(
    private val motionScale: Float = 1f,
) : PulledSurface {
    var hidden by mutableFloatStateOf(1f)
        private set
    var height by mutableIntStateOf(0)
    override var closing: Boolean by mutableStateOf(false)
        private set
    override val pulled: Boolean get() = hidden > 0f
    private var animation: Job? = null

    suspend fun show(curve: MotionCurve) {
        if (!closing) animateTo(0f, curve)
    }

    suspend fun hide(then: () -> Unit) {
        if (closing) return
        closing = true
        animateTo(1f, MotionCurve.Exit)
        then()
    }

    /** Shows the bottom [pulled] pixels of the sheet, as a finger pulling it up from outside does. */
    fun pullTo(pulled: Float) {
        if (height <= 0 || closing) return
        animation?.cancel()
        hidden = (1f - pulled / height).coerceIn(0f, 1f)
    }

    /** After a pull from outside: an upward fling or a sheet more than half shown opens; anything else closes. */
    suspend fun releasePull(
        velocity: Float,
        flingVelocity: Float,
        close: () -> Unit,
    ) {
        if (closing) return
        if (velocity < -flingVelocity || hidden < PULL_OPEN_FRACTION) show(MotionCurve.Enter) else close()
    }

    override fun dragBy(delta: Float): Float {
        if (height <= 0 || closing) return 0f
        animation?.cancel()
        val before = hidden
        hidden = (hidden + delta / height).coerceIn(0f, 1f)
        return (hidden - before) * height
    }

    override suspend fun release(
        velocity: Float,
        flingVelocity: Float,
        close: () -> Unit,
    ) {
        if (closing) return
        val rule = DismissRule(height * ChoiceSheetTokens.DISMISS_FRACTION, flingVelocity)
        if (rule.dismisses(hidden * height, velocity)) close() else show(MotionCurve.Standard)
    }

    private suspend fun animateTo(
        target: Float,
        curve: MotionCurve,
    ) {
        val job = currentCoroutineContext().job
        animation?.takeIf { it != job }?.cancel()
        animation = job
        try {
            val spec = Motion.tween<Float>(MotionSpeed.Normal, curve, motionScale)
            animate(hidden, target, animationSpec = spec) { value, _ -> hidden = value }
        } finally {
            if (animation == job) animation = null
        }
    }
}

/** How much of a pulled sheet must show at release for it to open. */
private const val PULL_OPEN_FRACTION = 0.5f
