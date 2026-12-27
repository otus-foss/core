package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ChoiceListTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aRowLeavingWhileAnotherLeavesKeepsItsLook() {
        var options by mutableStateOf(listOf("Orange", "Orange 2", "Orange 3"))
        compose.mainClock.autoAdvance = false
        compose.setContent {
            // Like an app's lookup, the row knows only the current options.
            val looks = options.associateWith { ChoiceRow(it) }
            ChoiceList(options, "Orange", row = looks::getValue, onSelect = {})
        }
        compose.mainClock.advanceTimeByFrame()
        options = listOf("Orange", "Orange 2")
        compose.mainClock.advanceTimeByFrame()
        options = listOf("Orange")
        compose.mainClock.advanceTimeByFrame()
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText("Orange").assertExists()
        compose.onNodeWithText("Orange 3").assertDoesNotExist()
    }

    @Test
    fun aRowOnItsWayOutCannotBePicked() {
        var options by mutableStateOf(listOf("Work", "Personal"))
        val picked = mutableListOf<String>()
        compose.mainClock.autoAdvance = false
        compose.setContent { ChoiceList(options, "Work", { ChoiceRow(it) }) { picked += it } }
        compose.mainClock.advanceTimeByFrame()
        compose.runOnIdle { options = listOf("Work") }
        compose.mainClock.advanceTimeBy(48)
        compose.onNodeWithText("Personal").performTouchInput { click() }
        compose.onNodeWithText("Personal").performClick()
        assertEquals(emptyList<String>(), picked)
    }
}
