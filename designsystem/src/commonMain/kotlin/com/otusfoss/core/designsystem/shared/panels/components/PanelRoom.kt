package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.motion.motionTween

/**
 * The room below the panel's header row: the expanded content, cut to the room, with the grab
 * handle at its bottom. A resting room is always composed; one that only an expansion grows is
 * composed only while grown, so its content takes no taps or screen reader focus when shut.
 */
@Composable
internal fun PanelRoom(motion: PanelMotion) {
    val resting = motion.restingHeight > 0.dp
    if (!resting && motion.expansion?.expanded != true) return
    Column(Modifier.clipToBounds()) {
        // Where a keyboard that opened the room goes first.
        val entry = motion.expansion?.let { Modifier.focusRequester(it.room).focusGroup() } ?: Modifier
        Box(Modifier.weight(1f).fillMaxWidth().then(entry)) {
            CompositionLocalProvider(LocalOnSurface provides true) { motion.expanded() }
        }
        if (resting) RestingHandle(grows = motion.expansion != null) else PanelHandle()
    }
}

/** A resting room's handle, which fades out while the room does not grow, and keeps its place. */
@Composable
private fun RestingHandle(grows: Boolean) {
    val shown by animateFloatAsState(if (grows) 1f else 0f, motionTween(), label = "Handle")
    Column(Modifier.fillMaxWidth().graphicsLayer { alpha = shown }) { PanelHandle() }
}

/**
 * Lets the user drag the panel taller and shorter with [expansion]; scrolling content inside hands
 * it what it does not scroll itself.
 */
@Composable
internal fun Modifier.expandable(expansion: PanelExpansion?): Modifier {
    if (expansion == null) return this
    return nestedScroll(expansion.connection).draggable(
        rememberDraggableState(expansion::drag),
        Orientation.Vertical,
        onDragStopped = { velocity -> expansion.release(velocity) },
    )
}
