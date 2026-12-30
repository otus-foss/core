package com.otusfoss.core.designsystem.calendar.month

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe

/** A phone as wide and tall as the design screens, at one pixel per dp. */
internal const val DESIGN_PHONE = "w412dp-h892dp-mdpi"

/** Inside the week strip's numbers, and inside the header's pill. */
internal const val STRIP_Y = 98f
internal const val HEADER_Y = 28f

private const val SWIPE_MILLIS = 200L
private const val DRAG_MILLIS = 800L
private const val SIDEWAYS = 260f
private const val MIDDLE_X = 206f

/** A quick sideways swipe at [y], toward the start of a left-to-right page with a negative [direction]. */
internal fun ComposeContentTestRule.swipeSideways(
    y: Float,
    direction: Float,
) {
    val from = Offset(MIDDLE_X - direction * SIDEWAYS / 2, y)
    onRoot().performTouchInput { swipe(from, from + Offset(direction * SIDEWAYS, 0f), SWIPE_MILLIS) }
    waitForIdle()
}

/** A slow vertical drag from [y] by [distance], down when positive. */
internal fun ComposeContentTestRule.dragPanel(
    y: Float,
    distance: Float,
) {
    val from = Offset(MIDDLE_X, y)
    onRoot().performTouchInput { swipe(from, from + Offset(0f, distance), DRAG_MILLIS) }
    waitForIdle()
}

internal fun ComposeContentTestRule.tap(name: String) {
    onNodeWithContentDescription(name).performClick()
    waitForIdle()
}
