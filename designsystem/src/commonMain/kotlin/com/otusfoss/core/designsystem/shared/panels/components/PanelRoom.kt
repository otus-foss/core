package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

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
        Box(Modifier.weight(1f).fillMaxWidth()) { motion.expanded() }
        if (resting) GrowingHandle(motion.expansion) else PanelHandle()
    }
}

/** A resting room's handle, which only a grown panel has: it eases in on the way to the first stop. */
@Composable
private fun GrowingHandle(expansion: PanelExpansion?) {
    if (expansion == null) return
    val share = { expansion.heldPosition.coerceIn(0f, 1f) }
    Column(
        Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val handle = measurable.measure(constraints)
                val height = (handle.height * share()).roundToInt()
                // Centered in the room as it opens, so the panel's edge never slices it.
                layout(handle.width, height) { handle.place(0, (height - handle.height) / 2) }
            }.graphicsLayer { alpha = share() },
    ) { PanelHandle() }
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
