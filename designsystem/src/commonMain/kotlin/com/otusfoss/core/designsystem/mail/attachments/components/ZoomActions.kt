package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animate
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Velocity
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.tokens.content.ZoomTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.hypot

/** Everything that moves a [ZoomState]: the gestures, the wheel, the keys, and accessibility. */
@Stable
internal class ZoomActions(
    val state: ZoomState,
    private val scope: CoroutineScope,
    private val zoomSpec: TweenSpec<Float>,
    private val stepSpec: TweenSpec<Float>,
    private val fling: FlingBehavior,
) {
    private var flinging = false

    /** Ends a fling, and reports whether one was running, so the touch that ends it is not also a tap. */
    fun catchFling(): Boolean {
        if (!flinging || state.motion?.isActive != true) return false
        state.stop()
        return true
    }

    /** Follows fingers that moved their center from [focus] by [pan], at the pinched zoom [raw]. */
    fun transform(
        focus: Offset,
        pan: Offset,
        raw: Float,
    ) {
        state.show(state.camera.zoomed(shownZoom(raw), focus, pan))
    }

    /** Settles a pinch below the fit back, or lets the content run on at the finger's [velocity]. */
    fun release(velocity: Velocity) {
        val layout = state.layout ?: return
        if (state.camera.scale < 1f) return zoomTo(scale = 1f, focus = layout.center)
        fling(velocity)
    }

    /**
     * The platform's own fling, as every list in the app has it. Its length follows the finger's speed,
     * which the fixed durations of `Motion` cannot express.
     */
    private fun fling(velocity: Velocity) {
        val speed = hypot(velocity.x, velocity.y)
        if (speed <= 0f) return
        val direction = Offset(velocity.x / speed, velocity.y / speed)
        val along =
            object : ScrollScope {
                override fun scrollBy(pixels: Float): Float =
                    if (state.pan(direction * pixels) == Offset.Zero) 0f else pixels
            }
        state.stop()
        flinging = true
        state.motion = scope.launch { with(fling) { along.performFling(speed) } }
    }

    /** Scrolls at once by [delta] content pixels, as a wheel does, and reports whether anything moved. */
    fun scrollBy(delta: Offset): Boolean {
        state.stop()
        return state.pan(delta) != Offset.Zero
    }

    /** Scrolls by [delta] content pixels with a short animation, and reports whether there was room. */
    fun stepBy(delta: Offset): Boolean {
        val from = state.target ?: state.camera
        val to = state.layout?.clamp(from.panned(delta)) ?: return false
        if (to != from) animate(to, stepSpec)
        return to != from
    }

    /** Zooms by [factor] at once around [focus], as Ctrl and a wheel do. */
    fun zoomBy(
        factor: Float,
        focus: Offset,
    ) {
        state.stop()
        val scale = (state.camera.scale * factor).coerceIn(1f, ZoomTokens.MAX_ZOOM)
        state.show(state.camera.zoomed(scale, focus))
    }

    /** Zooms in to the double-tapped [focus], or back out when already zoomed in. */
    fun toggleZoom(focus: Offset) {
        val zoomed = (state.target ?: state.camera).scale > 1f
        zoomTo(if (zoomed) 1f else ZoomTokens.DOUBLE_TAP_ZOOM, focus)
    }

    fun zoomTo(
        scale: Float,
        focus: Offset,
    ) {
        val layout = state.layout ?: return
        val to = scale.coerceIn(1f, ZoomTokens.MAX_ZOOM)
        animate(layout.clamp(state.camera.zoomed(to, focus)), zoomSpec)
    }

    private fun animate(
        to: ZoomCamera,
        spec: TweenSpec<Float>,
    ) {
        state.stop()
        flinging = false
        val from = state.camera
        state.target = to
        state.motion =
            scope.launch {
                animate(initialValue = 0f, targetValue = 1f, animationSpec = spec) { fraction, _ ->
                    state.showFrame(from.toward(to, fraction))
                }
                state.showFrame(to)
                state.target = null
            }
    }
}

/** What a pinch to [raw] shows: below the fit the pages only give a little. */
private fun shownZoom(raw: Float): Float = if (raw < 1f) 1f - (1f - raw) * ZoomTokens.UNDER_ZOOM_GIVE else raw

/** The pinch that would show [scale]. */
internal fun pinchedZoom(scale: Float): Float =
    if (scale < 1f) 1f - (1f - scale) / ZoomTokens.UNDER_ZOOM_GIVE else scale

@Composable
internal fun rememberZoomActions(state: ZoomState): ZoomActions {
    val scope = rememberCoroutineScope()
    val scale = LocalMotionScale.current
    val fling = ScrollableDefaults.flingBehavior()
    return remember(state, scale, fling) {
        ZoomActions(
            state = state,
            scope = scope,
            zoomSpec = Motion.tween(MotionSpeed.Normal, scale = scale),
            stepSpec = Motion.tween(MotionSpeed.Fast, scale = scale),
            fling = fling,
        )
    }
}
