package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.DemoPhoto
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ExpandingAvatarScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val demoPhoto = DemoPhoto()
    private val photo = ChipAvatar("AL", colorIndex = 0, imageBytes = demoPhoto.bytes)

    // Without a photo there is nothing to grow, so it is a plain avatar.
    @Test
    fun initials() = compose.screenshot("expanding_avatar_initials") { ExpandingAvatar(DemoPeople.ada, 64.dp) }

    @Test
    fun photo() =
        compose.screenshot("expanding_avatar_photo", { demoPhoto.awaitDecoded(this) }) {
            demoPhoto.Track()
            ExpandingAvatar(photo, 64.dp)
        }

    @Test
    fun opened() =
        compose.screenScreenshot("expanding_avatar_open", { open() }) {
            Page()
        }

    private fun ComposeContentTestRule.open() {
        demoPhoto.awaitDecoded(this)
        onNodeWithContentDescription("Show photo").performClick()
    }

    @Composable
    private fun Page() =
        Box(Modifier.fillMaxSize().padding(24.dp)) {
            demoPhoto.Track()
            ExpandingAvatar(photo, 64.dp)
        }
}
