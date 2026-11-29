package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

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
            ChoiceList(options.map { PlacedChoice(it, group = 0) }, "Orange", row = looks::getValue, onSelect = {})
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
}
