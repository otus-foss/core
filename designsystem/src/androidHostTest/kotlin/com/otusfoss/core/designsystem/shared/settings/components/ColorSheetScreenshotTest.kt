package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class ColorSheetScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun withReset() =
        compose.screenScreenshot("color_sheet") {
            ColorSheet("Accent", Color(0xFF5A7EA4), onPick = {}, onDismiss = {}, onReset = {})
        }

    @Test
    fun halfACodeCannotBeSaved() {
        compose.setContent { OtusTheme { ColorSheet("Accent", Color(0xFF5A7EA4), onPick = {}, onDismiss = {}) } }

        compose.onNode(hasSetTextAction()).performTextReplacement("#12345")

        compose.onNodeWithText("Done").assertIsNotEnabled()
    }

    @Test
    fun aRotationKeepsWhatWasTyped() {
        val restoration = StateRestorationTester(compose)
        var picked: Color? = null
        restoration.setContent {
            OtusTheme { ColorSheet("Accent", Color(0xFF5A7EA4), onPick = { picked = it }, onDismiss = {}) }
        }
        compose.onNode(hasSetTextAction()).performTextReplacement("#123456")

        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Done").performClick()
        compose.waitForIdle()

        assertEquals(Color(0xFF123456), picked)
    }
}
