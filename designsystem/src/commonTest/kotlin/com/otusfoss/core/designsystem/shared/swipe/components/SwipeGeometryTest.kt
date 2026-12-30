package com.otusfoss.core.designsystem.shared.swipe.components

import androidx.compose.foundation.gestures.DraggableAnchors
import kotlin.test.Test
import kotlin.test.assertEquals

class SwipeGeometryTest {
    @Test
    fun aReleaseCommitsOnlyPastTheThresholdTowardASideWithAnAction() {
        val anchors =
            DraggableAnchors {
                SwipeAnchor.EndToStart at -320f
                SwipeAnchor.Settled at 0f
                SwipeAnchor.StartToEnd at 320f
            }
        assertEquals(SwipeAnchor.Settled, swipeTarget(95f, 96f, anchors))
        assertEquals(SwipeAnchor.StartToEnd, swipeTarget(96f, 96f, anchors))
        assertEquals(SwipeAnchor.Settled, swipeTarget(-95f, 96f, anchors))
        assertEquals(SwipeAnchor.EndToStart, swipeTarget(-96f, 96f, anchors))

        val startOnly =
            DraggableAnchors {
                SwipeAnchor.Settled at 0f
                SwipeAnchor.StartToEnd at 320f
            }
        assertEquals(SwipeAnchor.Settled, swipeTarget(-200f, 96f, startOnly))
    }
}
