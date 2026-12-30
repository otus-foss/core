package com.otusfoss.core.designsystem.mail.attachments.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.IntSize
import com.otusfoss.core.designsystem.theme.OtusTheme
import kotlin.math.abs
import kotlin.test.assertTrue

internal const val PAGES_TAG = "pages"

/** A made-up document that records what it is asked to draw. */
internal class FakeDocument(
    ratios: List<Float>,
    private val drawable: Boolean = true,
) {
    data class Call(
        val index: Int,
        val size: IntSize,
        val part: Rect?,
    )

    val calls = mutableListOf<Call>()

    val pages =
        ZoomPages(ratios, describe = { "Page ${it + 1}" }) { index, size, part ->
            calls += Call(index, size, part)
            if (drawable) ImageBitmap(size.width, size.height) else null
        }
}

internal fun ComposeContentTestRule.showPages(
    document: FakeDocument,
    padding: PaddingValues = PaddingValues(),
) {
    setContent { PagesUnderTest(document, Modifier.fillMaxSize(), padding) }
}

@Composable
internal fun PagesUnderTest(
    document: FakeDocument,
    modifier: Modifier = Modifier.fillMaxSize(),
    padding: PaddingValues = PaddingValues(),
) {
    OtusTheme {
        Box(modifier) {
            ZoomablePages(document.pages, Modifier.fillMaxSize().testTag(PAGES_TAG), padding)
        }
    }
}

/** Where page [number], from 1, is on the screen, its zoom included and nothing clipped off. */
internal fun ComposeContentTestRule.page(number: Int): Rect {
    val coordinates = onNodeWithContentDescription("Page $number").fetchSemanticsNode().layoutInfo.coordinates
    return coordinates.findRootCoordinates().localBoundingBoxOf(coordinates, clipBounds = false)
}

internal fun ComposeContentTestRule.touch(block: TouchInjectionScope.() -> Unit) {
    onNodeWithTag(PAGES_TAG).performTouchInput(block)
}

/** Spreads or closes two fingers around [center], from [from] to [to] apart on each side of it. */
internal fun ComposeContentTestRule.pinchAt(
    center: Offset,
    from: Float,
    to: Float,
) = touch {
    down(0, center - Offset(from, 0f))
    down(1, center + Offset(from, 0f))
    for (step in 1..STEPS) {
        val apart = from + (to - from) * step / STEPS
        updatePointerTo(0, center - Offset(apart, 0f))
        updatePointerTo(1, center + Offset(apart, 0f))
        move()
    }
    up(0)
    up(1)
}

/** Drags one finger from [start] by [by] and holds it still before lifting, so nothing flings. */
internal fun ComposeContentTestRule.dragAndHold(
    start: Offset,
    by: Offset,
) = touch {
    down(start)
    for (step in 1..STEPS) moveTo(start + by * (step.toFloat() / STEPS))
    advanceEventTime(HOLD_MILLIS)
    up()
}

internal fun assertNear(
    expected: Float,
    actual: Float,
    tolerance: Float = 1.5f,
) = assertTrue(abs(expected - actual) <= tolerance, "expected $expected, was $actual")

private const val STEPS = 10
private const val HOLD_MILLIS = 300L
