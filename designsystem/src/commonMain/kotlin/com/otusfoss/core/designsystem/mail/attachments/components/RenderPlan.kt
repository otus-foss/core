package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** One call of [ZoomPages.render]. */
internal data class RenderRequest(
    val index: Int,
    val size: IntSize,
    val part: Rect? = null,
)

/** The pages worth holding a bitmap of, and what to draw for them, most urgent first. */
internal data class RenderPlan(
    val near: IntRange,
    val requests: List<RenderRequest>,
)

/** 16 MB of pixels, and no side a phone's GPU could not draw. */
private const val MOST_BASE_PIXELS = 4_000_000f
private const val LONGEST_BASE_SIDE = 4096f

/** A part is worth drawing once the screen has this many pixels for one of the page's bitmap. */
private const val WORTH_SHARPENING = 1.1f

/** The pages in view. */
internal fun PageLayout.visiblePages(camera: ZoomCamera): IntRange =
    pagesIn(camera.y, camera.y + viewport.height / camera.scale)

/**
 * The pages in view and those a screen above and below it, measured at fit, so zooming in does not drop
 * the neighbors' bitmaps.
 */
internal fun PageLayout.nearPages(camera: ZoomCamera): IntRange =
    pagesIn(camera.y - viewport.height, camera.y + viewport.height / camera.scale + viewport.height)

/** A page at fit, in pixels, or smaller where that would be too large a bitmap. */
internal fun PageLayout.baseSize(index: Int): IntSize {
    val height = heights[index]
    val shrink = min(1f, min(sqrt(MOST_BASE_PIXELS / (width * height)), LONGEST_BASE_SIDE / max(width, height)))
    return IntSize((width * shrink).roundToInt().coerceAtLeast(1), (height * shrink).roundToInt().coerceAtLeast(1))
}

/** What is in view of page [index] at screen resolution, or null when its page bitmap is sharp enough. */
private fun PageLayout.partRequest(
    index: Int,
    camera: ZoomCamera,
): RenderRequest? {
    val page = Rect(0f, 0f, width, heights[index])
    val left = camera.x.toFloat()
    val top = (camera.y - tops[index]).toFloat()
    val view = Rect(left, top, left + viewport.width / camera.scale, top + viewport.height / camera.scale)
    val shown = page.intersect(view)
    if (width * camera.scale <= baseSize(index).width * WORTH_SHARPENING || shown.isEmpty) return null
    val size =
        IntSize(
            (shown.width * camera.scale).roundToInt().coerceIn(1, viewport.width.roundToInt()),
            (shown.height * camera.scale).roundToInt().coerceIn(1, viewport.height.roundToInt()),
        )
    val part = Rect(shown.left / width, shown.top / page.height, shown.right / width, shown.bottom / page.height)
    return RenderRequest(index, size, part)
}

/** Page bitmaps for what is in view, then for its neighbors, then the sharp parts when zoomed in. */
internal fun PageLayout.renderPlan(camera: ZoomCamera): RenderPlan {
    val visible = visiblePages(camera)
    val near = nearPages(camera)
    val beside = near.filterNot { it in visible }.sortedBy { max(visible.first - it, it - visible.last) }
    val bases = (visible + beside).map { RenderRequest(it, baseSize(it)) }
    return RenderPlan(near, bases + visible.mapNotNull { partRequest(it, camera) })
}
