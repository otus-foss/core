package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Secondary actions without a symbol, which show as words beside the primary. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-xxhdpi")
class ActionBarWordsTest {
    @get:Rule val compose = createComposeRule()

    private val calls = mutableListOf<String>()

    @Composable
    private fun Bar(textScale: Float = 1f) =
        OnPage(textScale = textScale) {
            ActionBar(
                BarAction(UiAction("Accept", Res.drawable.symbol_check) { calls += "accept" }),
                secondary =
                    listOf(
                        BarAction(UiAction("Decline") { calls += "decline" }, on = false),
                        BarAction(UiAction("Maybe") { calls += "maybe" }, on = true),
                    ),
            )
        }

    @Test
    fun wordsRunTheirActionsAndSayWhichIsChosen() {
        compose.setContent { Bar() }

        compose.onNodeWithText("Decline").performClick()
        compose.onNodeWithText("Maybe").assertIsSelected().performClick()

        assertEquals(listOf("decline", "maybe"), calls)
    }

    @Test
    fun atLargeTextTheWordsTakeARowOfTheirOwn() {
        compose.setContent { Bar(textScale = 2f) }

        val words = compose.onNodeWithText("Decline").fetchSemanticsNode().boundsInRoot
        val primary = compose.onNodeWithContentDescription("Accept").fetchSemanticsNode().boundsInRoot
        assertTrue("the words stand above the primary", words.bottom <= primary.top)
    }

    @Test
    fun picture() = compose.screenshot("action_bar_words") { Bar() }

    @Test
    fun largeTextPicture() = compose.screenshot("action_bar_words_large_text") { Bar(textScale = 2f) }
}
