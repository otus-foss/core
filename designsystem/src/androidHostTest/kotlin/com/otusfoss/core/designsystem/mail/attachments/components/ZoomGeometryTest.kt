package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private val SCREEN = Size(360f, 640f)

private fun layout(
    ratios: List<Float>,
    viewport: Size = SCREEN,
    insets: PageInsets = PageInsets(),
    maxWidth: Float = 840f,
) = pageLayout(ratios, viewport, insets, gap = 8f, maxWidth = maxWidth)

class ZoomGeometryTest {
    @Test
    fun aSinglePageIsShownWholeAndCentered() {
        val layout = layout(listOf(0.5f))
        assertEquals(320f, layout.width)
        val camera = layout.clamp(ZoomCamera())
        assertEquals(-20.0, camera.x)
        assertEquals(0.0, camera.y)
    }

    @Test
    fun aLongScreenshotFillsTheWidthAndScrolls() {
        val layout = layout(listOf(0.1f))
        assertEquals(360f, layout.width)
        assertEquals(3600.0, layout.height)
        assertEquals(0.0, layout.clamp(ZoomCamera()).y)
    }

    @Test
    fun aWideWindowCapsThePagesAndCentersThem() {
        val layout = layout(listOf(0.707f, 0.707f), viewport = Size(1200f, 800f))
        assertEquals(840f, layout.width)
        assertEquals(-180.0, layout.clamp(ZoomCamera()).x)
    }

    @Test
    fun theInsetsStayFreeAtAnyZoom() {
        val layout = layout(List(5) { 1f }, insets = PageInsets(top = 100f, bottom = 50f))
        val top = layout.clamp(ZoomCamera(scale = 4f, y = -1_000.0))
        assertEquals(100f, ((0 - top.y) * top.scale).toFloat())
        val bottom = layout.clamp(ZoomCamera(scale = 4f, y = 100_000.0))
        assertEquals(590f, ((layout.height - bottom.y) * bottom.scale).toFloat())
    }

    @Test
    fun thousandsOfPagesKeepTheirPlacesAndOnlyTheNearOnesCount() {
        val layout = layout(List(5_000) { 1f })
        assertEquals(4_999 * 368.0 + 360, layout.height)
        assertEquals(3_000..3_001, layout.visiblePages(ZoomCamera(y = 3_000 * 368.0)))
        assertTrue(layout.nearPages(ZoomCamera(y = 3_000 * 368.0)).count() <= 7)
        assertEquals(4_999..4_999, layout.visiblePages(layout.clamp(ZoomCamera(scale = 5f, y = 1e9))))
    }

    @Test
    fun hostileRatiosAreReplacedOrCapped() {
        val ratios = listOf(Float.NaN, 0f, -2f, Float.POSITIVE_INFINITY, 1e-30f, 1e30f)
        val layout = layout(ratios)
        assertTrue(layout.heights.all { it in 1f..100_000f }, layout.heights.toList().toString())
        assertTrue(layout.height.isFinite())
        assertTrue(layout(emptyList()).pagesIn(0.0, 640.0).isEmpty())
    }

    @Test
    fun aHugePageIsDrawnSmallerThanItIs() {
        val size = layout(listOf(0.01f)).baseSize(0)
        assertTrue(size.height <= 4096 && size.width >= 1, size.toString())
    }

    @Test
    fun zoomingKeepsThePointUnderTheFocus() {
        val focus = Offset(100f, 200f)
        val before = ZoomCamera(scale = 2f, x = 30.0, y = 40.0)
        val after = before.zoomed(to = 4f, focus = focus)
        assertEquals(before.x + focus.x / 2, after.x + focus.x / 4)
        assertEquals(before.y + focus.y / 2, after.y + focus.y / 4)
    }

    @Test
    fun anAnchorReturnsToTheSamePlaceAfterARotation() {
        val tall = layout(List(10) { 1f })
        val wide = layout(List(10) { 1f }, viewport = Size(640f, 360f))
        val anchor = tall.anchorOf(ZoomCamera(y = 4 * 368.0 + 90))!!
        val camera = wide.cameraAt(anchor)
        assertEquals(wide.tops[4] + wide.heights[4] / 4, camera.y, 0.01)
    }
}
