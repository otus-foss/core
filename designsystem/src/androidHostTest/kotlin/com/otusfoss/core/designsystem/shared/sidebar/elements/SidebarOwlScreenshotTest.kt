package com.otusfoss.core.designsystem.shared.sidebar.elements

import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SidebarOwlScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // At rest: the test clock stops the endless idle animation before it moves.
    @Test
    fun resting() = compose.screenshot("sidebar_owl") { SidebarOwl(Modifier.height(96.dp)) }

    @Test
    fun restingLight() =
        compose.screenshot("sidebar_owl_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            SidebarOwl(Modifier.height(96.dp))
        }
}
