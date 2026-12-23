package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_error
import com.otusfoss.core.designsystem.resources.symbol_forum
import com.otusfoss.core.designsystem.resources.symbol_hide_image
import com.otusfoss.core.designsystem.resources.symbol_key
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class ContextLinesTest {
    @get:Rule
    val compose = createComposeRule()

    private val taps = mutableListOf<String>()

    @Test
    fun lines() = compose.screenshot("context_lines") { Lines() }

    @Test
    fun linesLight() =
        compose.screenshot("context_lines_light", palette = ThemeChoice(ThemeBase.Light).palette) { Lines() }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun largeText() =
        compose.screenshot("context_lines_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                Lines()
            }
        }

    @Test
    fun aLineAndItsButtonAreSeparateTouchTargets() {
        compose.screenshot("context_lines_taps") { Lines() }
        compose.onNodeWithText("6 of 6 messages").assertHeightIsAtLeast(Sizes.touchTarget).performClick()
        compose.onNodeWithText("Show").assertHeightIsAtLeast(Sizes.touchTarget).performClick()
        assertEquals(listOf("history", "show"), taps)
    }

    @Test
    fun history() =
        compose.screenshot("grown_history") {
            GrownLine(
                { 1f },
                line = { ContextLine(Res.drawable.symbol_forum, "2 of 5 messages", open = true) {} },
            ) { ThreadList(DemoRead.thread, current = 3, onSelect = {}) }
        }

    @Composable
    private fun Lines() =
        ContextLines {
            ContextLine(Res.drawable.symbol_forum, "6 of 6 messages", detail = "Latest", open = false) {
                taps += "history"
            }
            ContextLine(Res.drawable.symbol_error, "Not delivered to Anna Berg and 2 others", open = true) {}
            ContextLineText("550 5.1.1 The email account that you tried to reach does not exist.")
            ContextLine(
                Res.drawable.symbol_key,
                "418 205",
                detail = "One-time code",
                action = UiAction("Copy") {},
                wholeTitle = true,
            )
            ContextLine(
                Res.drawable.symbol_hide_image,
                "Images blocked for privacy",
                action = UiAction("Show") { taps += "show" },
            )
        }
}
