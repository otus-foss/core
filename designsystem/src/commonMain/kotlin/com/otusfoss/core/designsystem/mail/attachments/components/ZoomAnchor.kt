package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.ui.geometry.Offset

/** A document opens at its start, with the inset above it. */
internal fun PageLayout.top(): ZoomCamera = clamp(ZoomCamera(y = Double.NEGATIVE_INFINITY))

/**
 * A camera's place in terms of the pages rather than pixels, so it survives a rotation: the point [x]
 * of the width and [y] of page [page], from 0 to 1.
 */
internal data class ZoomAnchor(
    val page: Int,
    val x: Float,
    val y: Float,
    val scale: Float,
)

/** The viewport point an anchor holds: the reading position at the top at fit, the middle when zoomed. */
private fun PageLayout.anchorPoint(scale: Float): Offset = if (scale > 1f) center else Offset(center.x, insets.top)

internal fun PageLayout.anchorOf(camera: ZoomCamera): ZoomAnchor? {
    if (count == 0) return null
    val point = anchorPoint(camera.scale)
    val x = camera.x + point.x / camera.scale
    val y = camera.y + point.y / camera.scale
    val page = pageAt(y)
    return ZoomAnchor(page, (x / width).toFloat(), ((y - tops[page]) / heights[page]).toFloat(), camera.scale)
}

internal fun PageLayout.cameraAt(anchor: ZoomAnchor): ZoomCamera {
    if (count == 0) return ZoomCamera()
    val point = anchorPoint(anchor.scale)
    val page = anchor.page.coerceIn(0, count - 1)
    return clamp(
        ZoomCamera(
            scale = anchor.scale,
            x = (anchor.x * width - point.x / anchor.scale).toDouble(),
            y = tops[page] + anchor.y * heights[page] - point.y / anchor.scale,
        ),
    )
}
