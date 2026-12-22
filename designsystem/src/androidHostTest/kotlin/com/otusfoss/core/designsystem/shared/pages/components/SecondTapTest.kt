package com.otusfoss.core.designsystem.shared.pages.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
internal class SecondTapTest {
    @get:Rule val compose = createComposeRule()
    private var page by mutableStateOf("Schedule")
    private val pressed = mutableListOf<String>()

    @Test
    fun aDoubleTapPressesOnlyTheButtonThatChangedThePage() {
        show()
        tap()
        compose.mainClock.advanceTimeBy(BETWEEN_TAPS)
        tap()
        compose.mainClock.advanceTimeBy(SLIDE)
        assertEquals(listOf("Schedule"), pressed)
    }

    @Test
    fun thePageTakesTouchesOnceItHasArrived() {
        show()
        tap()
        compose.mainClock.advanceTimeBy(SLIDE)
        tap()
        compose.mainClock.advanceTimeBy(SLIDE)
        assertEquals(listOf("Schedule", "Form"), pressed)
    }

    private fun tap() =
        compose.onRoot().performTouchInput {
            down(center)
            up()
        }

    /** Two pages with a button in the same place; the Schedule's opens the form. */
    private fun show() {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            PageText {
                SlidingPages(page, depth = { if (it == "Form") 1 else 0 }, Modifier.ignoreSecondTap(page)) { shown ->
                    Box(
                        Modifier.fillMaxSize().clickable {
                            pressed += shown
                            page = "Form"
                        },
                    )
                }
            }
        }
        compose.mainClock.advanceTimeByFrame()
    }

    private companion object {
        const val BETWEEN_TAPS = 80L
        const val SLIDE = 400L
    }
}
