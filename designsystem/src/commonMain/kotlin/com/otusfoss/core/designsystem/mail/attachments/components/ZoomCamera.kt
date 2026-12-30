package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.util.lerp

/**
 * What of a [PageLayout] the viewport shows: [x] and [y] are the point of the pages at fit that sits at
 * the viewport's top left corner, and [scale] is the zoom. Doubles keep thousands of pages sharp.
 */
internal data class ZoomCamera(
    val scale: Float = 1f,
    val x: Double = 0.0,
    val y: Double = 0.0,
)

/** Moves the content by [delta] viewport pixels, as a finger does. */
internal fun ZoomCamera.panned(delta: Offset): ZoomCamera = copy(x = x - delta.x / scale, y = y - delta.y / scale)

/** Zooms to [to], keeping the point of the pages under [focus] there, then moved on by [pan]. */
internal fun ZoomCamera.zoomed(
    to: Float,
    focus: Offset,
    pan: Offset = Offset.Zero,
): ZoomCamera =
    ZoomCamera(
        scale = to,
        x = x + focus.x / scale - (focus.x + pan.x) / to,
        y = y + focus.y / scale - (focus.y + pan.y) / to,
    )

/** The camera [fraction] of the way to [other], on which every point of the pages moves in a straight line. */
internal fun ZoomCamera.toward(
    other: ZoomCamera,
    fraction: Float,
): ZoomCamera {
    val between = lerp(scale, other.scale, fraction)

    fun axis(
        from: Double,
        to: Double,
    ): Double = (from * scale + (to * other.scale - from * scale) * fraction) / between
    return ZoomCamera(between, axis(x, other.x), axis(y, other.y))
}

/** The origins that keep the pages in view along one axis. */
private fun limits(
    length: Double,
    viewport: Float,
    before: Float,
    after: Float,
    scale: Float,
): ClosedFloatingPointRange<Double> {
    val room = viewport - before - after
    if (length * scale <= room) {
        val centered = -(before + (room - length * scale) / 2) / scale
        return centered..centered
    }
    return (-before / scale).toDouble()..length - (viewport - after) / scale
}

internal fun PageLayout.limitsX(scale: Float) =
    limits(width.toDouble(), viewport.width, insets.left, insets.right, scale)

internal fun PageLayout.limitsY(scale: Float) = limits(height, viewport.height, insets.top, insets.bottom, scale)

/** [camera] moved back so the pages cannot leave the view; pages that fit are centered. */
internal fun PageLayout.clamp(camera: ZoomCamera): ZoomCamera =
    camera.copy(
        x = camera.x.coerceIn(limitsX(camera.scale)),
        y = camera.y.coerceIn(limitsY(camera.scale)),
    )
