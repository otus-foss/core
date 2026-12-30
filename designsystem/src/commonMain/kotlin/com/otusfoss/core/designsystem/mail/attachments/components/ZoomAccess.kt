package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.focusable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.ScrollAxisRange
import androidx.compose.ui.semantics.horizontalScrollAxisRange
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.verticalScrollAxisRange
import com.otusfoss.core.designsystem.theme.tokens.content.ZoomTokens

/** The arrow keys and Page Up and Down scroll, and leave a key alone at the end so focus moves on. */
internal fun Modifier.zoomKeys(
    state: ZoomState,
    actions: ZoomActions,
    step: Float,
): Modifier =
    onKeyEvent { event ->
        if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
        val page = (state.layout?.viewport?.height ?: 0f) * ZoomTokens.PAGE_KEY_SHARE
        val delta =
            when (event.key) {
                Key.DirectionUp -> Offset(0f, step)
                Key.DirectionDown -> Offset(0f, -step)
                Key.DirectionLeft -> Offset(step, 0f)
                Key.DirectionRight -> Offset(-step, 0f)
                Key.PageUp -> Offset(0f, page)
                Key.PageDown -> Offset(0f, -page)
                else -> return@onKeyEvent false
            }
        actions.stepBy(delta)
    }.focusable()

/** How far the view is along one axis and how far it can go, in screen pixels. */
private fun scrollRange(
    origin: Double,
    limits: ClosedFloatingPointRange<Double>,
    scale: Float,
): Pair<Float, Float> =
    ((origin - limits.start) * scale).toFloat() to ((limits.endInclusive - limits.start) * scale).toFloat()

/** Lets a screen reader scroll through the pages. */
internal fun Modifier.zoomScrollSemantics(
    state: ZoomState,
    actions: ZoomActions,
): Modifier {
    fun vertical(): Pair<Float, Float> {
        val layout = state.layout ?: return 0f to 0f
        return scrollRange(state.camera.y, layout.limitsY(state.camera.scale), state.camera.scale)
    }

    fun horizontal(): Pair<Float, Float> {
        val layout = state.layout ?: return 0f to 0f
        return scrollRange(state.camera.x, layout.limitsX(state.camera.scale), state.camera.scale)
    }
    return semantics {
        verticalScrollAxisRange = ScrollAxisRange(value = { vertical().first }, maxValue = { vertical().second })
        horizontalScrollAxisRange = ScrollAxisRange(value = { horizontal().first }, maxValue = { horizontal().second })
        scrollBy { x, y -> actions.scrollBy(Offset(-x, -y)) }
    }
}

/** "Zoom in" and "Zoom out" for a screen reader, each only while it can do something. */
@Composable
internal fun rememberZoomAccessibilityActions(
    state: ZoomState,
    actions: ZoomActions,
): List<CustomAccessibilityAction> {
    val full by remember(state) { derivedStateOf { state.camera.scale >= ZoomTokens.MAX_ZOOM } }
    val zoomed by remember(state) { derivedStateOf { state.camera.scale > 1f } }

    fun zoom(
        label: String,
        factor: Float,
    ) = CustomAccessibilityAction(label) {
        val layout = state.layout ?: return@CustomAccessibilityAction false
        actions.zoomTo(state.camera.scale * factor, layout.center)
        true
    }
    return remember(actions, full, zoomed) {
        listOfNotNull(
            zoom("Zoom in", ZoomTokens.DOUBLE_TAP_ZOOM).takeUnless { full },
            zoom("Zoom out", 1 / ZoomTokens.DOUBLE_TAP_ZOOM).takeIf { zoomed },
        )
    }
}
