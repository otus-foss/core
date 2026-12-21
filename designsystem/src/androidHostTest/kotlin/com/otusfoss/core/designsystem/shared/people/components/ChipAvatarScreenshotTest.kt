package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_home
import com.otusfoss.core.designsystem.resources.symbol_work
import com.otusfoss.core.designsystem.screenshot.DemoPhoto
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.elements.BadgedAvatar
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ChipAvatarScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val photo = DemoPhoto()

    private val avatars =
        listOf(
            DemoPeople.ada,
            ChipAvatar("W", colorIndex = 0, color = FolderColor.Green, symbol = Res.drawable.symbol_work),
            ChipAvatar("H", colorIndex = 0, customColor = Color(0xFFF2C94C), symbol = Res.drawable.symbol_home),
            ChipAvatar("MC", colorIndex = 0, color = FolderColor.Red),
            ChipAvatar("AL", colorIndex = 0, imageBytes = photo.bytes),
        )

    // Initials, a symbol on a theme color, one on a custom color, initials on a color, and a photo.
    @Test
    fun personAvatars() =
        compose.screenshot("person_avatar_kinds", { photo.awaitDecoded(this) }) {
            photo.Track()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                avatars.forEach { PersonAvatar(it, 40.dp) }
            }
        }

    @Test
    fun badges() =
        compose.screenshot("person_badge_kinds", { photo.awaitDecoded(this) }) {
            photo.Track()
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                avatars.forEach { badge ->
                    BadgedAvatar({ PersonBadge(badge) }) { PersonAvatar(DemoPeople.tomas.avatar, 40.dp) }
                }
            }
        }
}
