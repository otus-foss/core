package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.Job

/** The zoom and scroll position of [ZoomablePages], and the animation that moves them. */
@Stable
internal class ZoomState(
    private var saved: ZoomAnchor? = null,
) {
    var layout: PageLayout? by mutableStateOf(null)
        private set

    var camera: ZoomCamera by mutableStateOf(ZoomCamera())
        private set

    /** The running fling or animation. */
    var motion: Job? = null

    /** Where the running animation ends, so a command during it starts from where it was going. */
    var target: ZoomCamera? = null

    /** Takes a new layout and keeps the same place of the pages in view. */
    fun fit(next: PageLayout) {
        Snapshot.withoutReadObservation {
            val anchor = anchor()
            stop()
            layout = next
            camera = anchor?.let(next::cameraAt) ?: next.top()
        }
    }

    fun stop() {
        motion?.cancel()
        motion = null
        target = null
    }

    /** Shows [next], moved back within the limits. */
    fun show(next: ZoomCamera) {
        camera = layout?.clamp(next) ?: return
    }

    /** Shows a frame of an animation, whose ends are within the limits but whose path need not be. */
    fun showFrame(next: ZoomCamera) {
        camera = next
    }

    /** Moves the content by [delta] viewport pixels and returns how far it went. */
    fun pan(delta: Offset): Offset {
        val before = camera
        show(before.panned(delta))
        val x = (before.x - camera.x) * camera.scale
        val y = (before.y - camera.y) * camera.scale
        return Offset(x.toFloat(), y.toFloat())
    }

    private fun anchor(): ZoomAnchor? = layout?.anchorOf(camera) ?: saved

    companion object {
        val Saver: Saver<ZoomState, Any> =
            listSaver(
                save = { state -> state.anchor()?.let { listOf(it.page, it.x, it.y, it.scale) }.orEmpty() },
                restore = { saved ->
                    val page = saved.first() as Int
                    val (x, y, scale) = saved.drop(1).map { it as Float }
                    ZoomState(ZoomAnchor(page, x, y, scale))
                },
            )
    }
}

@Composable
internal fun rememberZoomState(): ZoomState = rememberSaveable(saver = ZoomState.Saver) { ZoomState() }
