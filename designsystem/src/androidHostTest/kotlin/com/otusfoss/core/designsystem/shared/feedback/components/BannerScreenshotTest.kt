package com.otusfoss.core.designsystem.shared.feedback.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_beach_access
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** A banner whose text fits, and one whose text fades out before the button. */
@RunWith(RobolectricTestRunner::class)
class BannerScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun banners() = compose.screenshot("banner") { Banners() }

    @Test
    fun bannersLight() =
        compose.screenshot("banner_light", palette = ThemeChoice(ThemeBase.Light).palette) { Banners() }

    @Test
    fun bannersBlack() =
        compose.screenshot("banner_black", palette = ThemeChoice(ThemeBase.Black).palette) { Banners() }

    @Composable
    private fun Banners() {
        Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Out of office until Nov 13", "The Analytical Engine Company until Nov 13").forEach {
                Banner(Res.drawable.symbol_beach_access, it, listOf(UiAction("Turn off") {}))
            }
        }
    }
}
