package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.positionChange

/** Hands [onMove] each move of a drag that nothing above the page took. */
suspend fun PointerInputScope.trackPage(onMove: (Offset) -> Unit) =
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        var pressed = true
        while (pressed) {
            val change = awaitPointerEvent().changes.first()
            if (!change.isConsumed) onMove(change.positionChange())
            pressed = change.pressed
        }
    }
