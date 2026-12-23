package com.otusfoss.core.designsystem.shared.pages.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.zIndex
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale

/**
 * Shows [base] and, while [item] is set, a page for it on top, such as an open message over its
 * list. The page slides in from the end edge and pushes [base] out, as [SlidingPages] does; when
 * [item] clears, the page keeps its last item while it slides back out. [base] stays composed
 * throughout, so it keeps its scroll and state. Chrome that both draw, such as their
 * [ContextPanel][com.otusfoss.core.designsystem.shared.panels.components.ContextPanel] and action bar,
 * stays in place while the rest slides.
 */
@Composable
public fun <T : Any> SlidingOverlay(
    item: T?,
    modifier: Modifier = Modifier,
    base: @Composable () -> Unit,
    overlay: @Composable (T) -> Unit,
) {
    val motionScale = LocalMotionScale.current
    val parent = LocalPageMotion.current
    val sign = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f
    val last = remember { LastItem<T>() }
    if (item != null) last.value = item
    val transition = updateTransition(item != null, label = "Overlay")
    val progress =
        transition.animateFloat(
            transitionSpec = { pageSlide(back = !targetState, motionScale) },
            label = "Overlay slide",
        ) { if (it) 1f else 0f }
    val host = rememberChromeHost(parent)
    val sliding = { transition.currentState != transition.targetState }
    val (baseMotion, overlayMotion) =
        remember(parent, host, sign) {
            lateinit var overlayPage: PageMotion
            val basePage =
                PageMotion(
                    parent,
                    host,
                    sign,
                    fraction = { -progress.value },
                    leaving = { transition.targetState },
                    partner = { overlayPage.takeIf { sliding() } },
                )
            overlayPage =
                PageMotion(
                    parent,
                    host,
                    sign,
                    fraction = { 1f - progress.value },
                    leaving = { !transition.targetState },
                    partner = { basePage.takeIf { sliding() } },
                )
            basePage to overlayPage
        }
    Box(modifier.hostingChrome(parent, host)) {
        // The page being returned to draws on top, as [SlidingPages] draws the arriving page.
        Box(Modifier.zIndex(if (transition.targetState) 0f else 1f).slidingPage(baseMotion)) {
            CompositionLocalProvider(LocalPageMotion provides baseMotion) { base() }
        }
        val shown = last.value
        if (shown != null && (transition.currentState || transition.targetState)) {
            Box(Modifier.slidingPage(overlayMotion)) {
                CompositionLocalProvider(LocalPageMotion provides overlayMotion) { overlay(shown) }
            }
        }
    }
}

/**
 * The last item an overlay showed, which it keeps while it leaves. It sits outside snapshot state,
 * since it only changes along with the overlay's own item.
 */
internal class LastItem<T> {
    var value: T? = null
}
