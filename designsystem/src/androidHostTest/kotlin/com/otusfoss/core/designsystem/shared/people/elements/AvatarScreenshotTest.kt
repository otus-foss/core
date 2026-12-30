package com.otusfoss.core.designsystem.shared.people.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_work
import com.otusfoss.core.designsystem.screenshot.gradientPng
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.LocalOnSelectedFill
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class AvatarScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun initialsOnTheirSurfaceAndOnGray() =
        compose.screenshot("avatar_surfaces", palette = ThemeChoice(ThemeBase.Light).palette) {
            Row {
                Avatar("AL", Modifier.padding(8.dp))
                CompositionLocalProvider(LocalOnSelectedFill provides true) {
                    Box(Modifier.background(OtusColors.selectedFill).padding(8.dp)) { Avatar("AL") }
                }
            }
        }

    @Test
    fun sizes() =
        compose.screenshot("avatar_sizes") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(20.dp, 32.dp, 64.dp).forEach { Avatar("AL", size = it) }
            }
        }

    @Test
    fun symbols() =
        compose.screenshot("avatar_symbol") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(20.dp, 32.dp, 64.dp).forEach {
                    Avatar(
                        "",
                        size = it,
                        fill = OtusColors.accentDark,
                        symbol = Res.drawable.symbol_work,
                        content = OtusColors.onAccent,
                    )
                }
            }
        }

    @Test
    fun decodedImage() {
        val image = assertNotNull(decodeAvatarImage(gradientPng()))
        compose.screenshot("avatar_image") { Avatar("AL", image = image) }
    }

    @Test
    fun anImageWiderThan4096PixelsIsDownsampledToo() {
        val image = assertNotNull(decodeImage(gradientPng(width = 6000, height = 120), maxSize = 160))
        assertTrue(image.width in 1..160, "Width ${image.width}")
    }
}
