package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.motion.Motion
import com.otusfoss.core.designsystem.theme.motion.MotionCurve
import com.otusfoss.core.designsystem.theme.tokens.layout.PanelTokens
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * How far a [ThemePhonePreview] has grown from its lower half to the taller phone, from 0 to 1. A
 * tap runs the whole way with [toggle]; a drag follows the finger with [drag] and [settle] finishes it.
 */
@Stable
public class PhoneExpansion internal constructor(
    private val scope: CoroutineScope,
) {
    internal val progress = Animatable(0f)

    /** How many pixels the phone grows by, once it is measured. */
    internal var reach by mutableFloatStateOf(0f)
    internal var fling = 0f
    internal var density = 1f
    internal var motionScale = 1f

    /** Whether the phone is grown or on its way there. */
    public val expanded: Boolean
        get() = progress.targetValue > HALFWAY

    public fun toggle() {
        animateTo(if (expanded) 0f else 1f)
    }

    public fun collapse() {
        animateTo(0f)
    }

    /** Follows a drag by [delta] pixels and returns how many of them the phone grew or shrank by. */
    internal fun drag(delta: Float): Float {
        if (reach <= 0f) return 0f
        val before = progress.value
        val after = (before + delta / reach).coerceIn(0f, 1f)
        scope.launch(start = CoroutineStart.UNDISPATCHED) { progress.snapTo(after) }
        return (after - before) * reach
    }

    /** Finishes what a drag left partway and returns the [velocity] that is left, all of it at either end. */
    internal fun settle(velocity: Float): Float {
        if (progress.value == 0f || progress.value == 1f) return velocity
        val grows = if (abs(velocity) > fling) velocity > 0f else progress.value > HALFWAY
        animateTo(if (grows) 1f else 0f)
        return 0f
    }

    private fun animateTo(target: Float) {
        val curve = if (target > progress.value) MotionCurve.Enter else MotionCurve.Exit
        scope.launch { progress.animateTo(target, paced(abs(target - progress.value), curve)) }
    }

    /** A tween across [share] of the growth, at one pace whatever the phone's size. */
    private fun paced(
        share: Float,
        curve: MotionCurve,
    ): AnimationSpec<Float> = Motion.paced((reach * share / density).dp, curve, motionScale)
}

@Composable
public fun rememberPhoneExpansion(): PhoneExpansion {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    // The reach is measured while shrunk, so a new window size starts from a shrunk phone.
    return remember(scope, LocalWindowInfo.current.containerSize) { PhoneExpansion(scope) }.apply {
        fling = with(density) { PanelTokens.sheetCloseFling.toPx() }
        this.density = density.density
        motionScale = LocalMotionScale.current
    }
}

/**
 * A vertical drag grows the phone downward and shrinks it upward, in step with the finger. What the
 * phone has no use for scrolls the page it is on, which it can fill on a wide screen. A page that is
 * scrolled comes back to its top before the phone grows.
 */
@Composable
internal fun Modifier.dragsPhone(expansion: PhoneExpansion): Modifier {
    val page = remember { NestedScrollDispatcher() }
    val drags =
        rememberScrollableState { delta ->
            val back = if (delta > 0f) page.scrollBy(delta) else 0f
            // The phone's reach is measured again at the page's top, so it grows from the next step on.
            if (back > 0f) back else expansion.drag(delta)
        }
    return nestedScroll(DispatchOnly, page)
        .scrollable(drags, Orientation.Vertical, flingBehavior = remember(expansion) { PhoneFling(expansion) })
}

/** Scrolls what is around this by [delta] pixels and returns how many of them it took. */
private fun NestedScrollDispatcher.scrollBy(delta: Float): Float =
    dispatchPostScroll(Offset.Zero, Offset(0f, delta), NestedScrollSource.UserInput).y

private object DispatchOnly : NestedScrollConnection

private class PhoneFling(
    private val expansion: PhoneExpansion,
) : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float = expansion.settle(initialVelocity)
}

private const val HALFWAY = 0.5f
