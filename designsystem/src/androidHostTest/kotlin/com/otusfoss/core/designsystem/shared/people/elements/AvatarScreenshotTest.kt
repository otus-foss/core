package com.otusfoss.core.designsystem.shared.people.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_work
import com.otusfoss.core.designsystem.screenshot.gradientPng
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.OtusColors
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
    fun initialsByColor() =
        compose.screenshot("avatar_initials_colors") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { Avatar("AL", fill = avatarFill(it)) }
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
                    Avatar("", size = it, fill = OtusColors.accentDark, symbol = Res.drawable.symbol_work)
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
