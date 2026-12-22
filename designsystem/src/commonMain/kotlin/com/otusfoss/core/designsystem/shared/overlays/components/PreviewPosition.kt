package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import com.otusfoss.core.designsystem.shared.swipe.components.DismissRule
import com.otusfoss.core.designsystem.shared.swipe.components.settleBack
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.tokens.overlays.ChoiceSheetTokens
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.job

/**
 * Where a [PreviewOverlay] is between its row and its resting place: [open] is 0 on the row and 1
 * at rest, and [pull] is how many pixels a finger dragged it down from there. [motionScale] is the
 * [com.otusfoss.core.designsystem.theme.motion.LocalMotionScale] of the overlay that owns it.
 */
@Stable
internal class PreviewPosition(
    private val motionScale: Float = 1f,
) : PulledSurface {
    var open by mutableFloatStateOf(0f)
        private set
    var pull by mutableFloatStateOf(0f)
        private set

    /** Whether anything of the preview is on screen. */
    var visible by mutableStateOf(false)
        private set
    override var closing: Boolean by mutableStateOf(false)
        private set
    override val pulled: Boolean get() = pull > 0f

    /** Whether it fades where it is instead of shrinking onto its row, as when its item opens as a page. */
    var fadesInPlace by mutableStateOf(false)

    /** The height of the card and its menu in px, set as they are measured. */
    var height by mutableIntStateOf(0)

    /** Where the row was when the preview opened, so one that moves later does not move the preview along. */
    var anchor: Rect? = null

    /** How strongly the page behind is dimmed, from 0 to 1: less the further the preview is pulled down. */
    val dim: Float get() = open * (1f - pull / height.coerceAtLeast(1)).coerceIn(0f, 1f)

    private var settling: Job? = null

    suspend fun show() {
        visible = true
        closing = false
        fadesInPlace = false
        animateOpen(1f, MotionCurve.Enter)
    }

    /** Closes the preview, back onto its row unless it [fadesInPlace]. */
    suspend fun hide() {
        if (!visible) return
        closing = true
        settling?.cancel()
        animateOpen(0f, MotionCurve.Exit)
        visible = false
        pull = 0f
        anchor = null
    }

    override fun dragBy(delta: Float): Float {
        if (closing) return 0f
        settling?.cancel()
        val before = pull
        pull = (pull + delta).coerceAtLeast(0f)
        return pull - before
    }

    override suspend fun release(
        velocity: Float,
        flingVelocity: Float,
        close: () -> Unit,
    ) {
        if (closing) return
        val rule = DismissRule(height * ChoiceSheetTokens.DISMISS_FRACTION, flingVelocity)
        if (rule.dismisses(pull, velocity)) return close()
        settling = currentCoroutineContext().job
        settleBack(pull, motionScale) { pull = it }
    }

    private suspend fun animateOpen(
        target: Float,
        curve: MotionCurve,
    ) {
        val spec = Motion.tween<Float>(MotionSpeed.Normal, curve, motionScale)
        animate(open, target, animationSpec = spec) { value, _ -> open = value }
    }
}
