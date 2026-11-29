package com.otusfoss.core.designsystem.shared.sidebar.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.brand.AppIconStyle
import com.otusfoss.core.designsystem.theme.colors.AccentPreset
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w360dp-h640dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SidebarFooterScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun upToDate() =
        compose.screenshot("sidebar_footer") {
            SidebarFooter("Nightly", "17.10.26", WIDTH)
        }

    @Test
    fun updateAvailable() =
        compose.screenshot("sidebar_footer_update") {
            SidebarFooter("Nightly", "17.10.26", WIDTH, onUpdate = {})
        }

    @Test
    fun updateDownloading() =
        compose.screenshot("sidebar_footer_downloading") {
            SidebarFooter("Nightly", "18.10.26", WIDTH, updateProgress = 0.6f)
        }

    @Test
    fun owlSmilesAfterTap() =
        compose.screenshot(
            "sidebar_footer_smile",
            {
                onNodeWithContentDescription("Otus owl").performClick()
                mainClock.advanceTimeBy(SMILE_MILLIS)
            },
        ) {
            compose.mainClock.autoAdvance = false
            SidebarFooter("Stable", "1.0", WIDTH)
        }

    @Test
    fun allIconStyles() =
        compose.screenshot("sidebar_footer_styles") {
            Column(WIDTH) {
                AppIconStyle.entries.forEach { style ->
                    SidebarFooter(style.name, "1.0", iconStyle = style)
                }
            }
        }

    @Test
    fun allIconStylesSmiling() =
        compose.screenshot(
            "sidebar_footer_styles_smile",
            {
                val owls = onAllNodesWithContentDescription("Otus owl")
                repeat(AppIconStyle.entries.size) { index -> owls[index].performClick() }
                mainClock.advanceTimeBy(SMILE_MILLIS)
            },
        ) {
            compose.mainClock.autoAdvance = false
            Column(WIDTH) {
                AppIconStyle.entries.forEach { style ->
                    SidebarFooter(style.name, "1.0", iconStyle = style)
                }
            }
        }

    @Test
    fun stylesOnLight() =
        compose.screenshot(
            "sidebar_footer_styles_light",
            palette = ThemeChoice(ThemeBase.Light, AccentPreset.OtusBlue.color).palette,
        ) {
            Column(WIDTH) {
                SidebarFooter("Monochrome", "1.0", iconStyle = AppIconStyle.Monochrome)
                SidebarFooter("Chrome", "1.0", iconStyle = AppIconStyle.Chrome)
                SidebarFooter("Bi", "1.0", iconStyle = AppIconStyle.Bi)
            }
        }

    private companion object {
        val WIDTH = Modifier.width(320.dp)

        /** Partway into the smile, while the owl squints. */
        const val SMILE_MILLIS = 400L
    }
}
