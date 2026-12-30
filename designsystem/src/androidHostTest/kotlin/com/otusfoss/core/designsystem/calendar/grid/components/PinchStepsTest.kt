package com.otusfoss.core.designsystem.calendar.grid.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-mdpi")
class PinchStepsTest {
    @get:Rule val compose = createComposeRule()

    private val steps = mutableListOf<String>()
    private val scroll = ScrollState(0)
    private var taps = 0
    private var holds = 0

    @BeforeTest
    fun show() =
        compose.setContent {
            val pinched = Modifier.pinchSteps({ steps += "spread" }, { steps += "pinch" })
            Box(
                Modifier
                    .size(PAGE.dp)
                    .testTag("page")
                    .then(pinched)
                    .verticalScroll(scroll),
            ) {
                Box(
                    Modifier.fillMaxWidth().height((PAGE * 3).dp).pointerInput(Unit) {
                        detectTapGestures(onTap = { taps++ }, onLongPress = { holds++ })
                    },
                )
            }
        }

    @Test
    fun spreadingIsOneStepHoweverFarTheFingersGo() {
        touch { twoFingers(from = 40f, to = 360f) }
        assertEquals(listOf("spread"), steps)
    }

    @Test
    fun closingIsOneStepHoweverFarTheFingersGo() {
        touch { twoFingers(from = 360f, to = 40f) }
        assertEquals(listOf("pinch"), steps)
    }

    @Test
    fun aSmallChangeIsNoStep() {
        touch { twoFingers(from = 100f, to = 130f) }
        assertEquals(emptyList(), steps)
    }

    @Test
    fun theNextGestureStepsAgain() {
        touch { twoFingers(from = 100f, to = 200f) }
        touch { twoFingers(from = 200f, to = 100f) }
        assertEquals(listOf("spread", "pinch"), steps)
    }

    @Test
    fun twoFingersMovingTogetherNeitherScrollNorTap() {
        touch {
            down(0, Offset(100f, 300f))
            down(1, Offset(200f, 300f))
            repeat(MOVES) {
                moveBy(0, Offset(0f, -20f))
                moveBy(1, Offset(0f, -20f))
            }
            up(0)
            up(1)
        }
        compose.runOnIdle { assertEquals(0, scroll.value) }
        assertEquals(0, taps)
    }

    @Test
    fun twoRestingFingersDoNotHold() {
        touch {
            down(0, Offset(100f, 200f))
            down(1, Offset(200f, 200f))
            advanceEventTime(viewConfiguration.longPressTimeoutMillis * 2)
            up(0)
            up(1)
        }
        compose.waitForIdle()
        assertEquals(0, holds)
    }

    @Test
    fun theFingerLeftAfterAPinchDoesNotScroll() {
        touch {
            down(0, Offset(100f, 300f))
            down(1, Offset(200f, 300f))
            up(1)
            repeat(MOVES) { moveBy(0, Offset(0f, -20f)) }
            up(0)
        }
        compose.runOnIdle { assertEquals(0, scroll.value) }
    }

    @Test
    fun oneFingerScrollsTapsAndHoldsAsIfNothingWereThere() {
        touch { click() }
        touch { longClick() }
        touch { swipeUp() }
        compose.runOnIdle { assertTrue(scroll.value > 0) }
        assertEquals(1, taps)
        assertEquals(1, holds)
        assertEquals(emptyList(), steps)
    }

    private fun touch(gesture: TouchInjectionScope.() -> Unit) {
        compose.onNodeWithTag("page").performTouchInput(gesture)
    }

    /** Two fingers on a level line that go from [from] apart to [to] apart. */
    private fun TouchInjectionScope.twoFingers(
        from: Float,
        to: Float,
    ) {
        fun at(
            apart: Float,
            side: Int,
        ) = center + Offset(apart / 2 * side, 0f)
        down(0, at(from, -1))
        down(1, at(from, 1))
        (1..MOVES).map { from + (to - from) * it / MOVES }.forEach { apart ->
            updatePointerTo(0, at(apart, -1))
            updatePointerTo(1, at(apart, 1))
            move()
        }
        up(0)
        up(1)
    }
}

private const val PAGE = 400
private const val MOVES = 10
