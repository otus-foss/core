package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.avatar.ui.presentation.DemoAvatars
import com.otusfoss.core.avatar.ui.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The avatar sheet for an address without an avatar, and for ones with letters or an icon. */
@RunWith(RobolectricTestRunner::class)
class AvatarSheetScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun generated() = shot("avatar_sheet_generated", DemoAvatars.generated())

    @Test
    fun generatedWithoutPhotos() = shot("avatar_sheet_no_photos", DemoAvatars.generated(), canPick = false)

    @Test
    fun websiteIconsOff() = shot("avatar_sheet_website_icons_off", DemoAvatars.generated(), websiteIcons = false)

    @Test
    fun letters() = shot("avatar_sheet_letters", DemoAvatars.styled(DemoAvatars.lettersStyle))

    @Test
    fun icon() = shot("avatar_sheet_icon", DemoAvatars.styled(DemoAvatars.iconStyle))

    private fun shot(
        name: String,
        shown: ResolvedAvatar,
        canPick: Boolean = true,
        websiteIcons: Boolean = true,
    ) = compose.screenScreenshot(name) {
        CompositionLocalProvider(LocalWebsiteIcons provides websiteIcons) {
            AvatarSheet(
                "ada@example.org",
                "example.org",
                shown,
                pickPhoto = if (canPick) ({ null }) else null,
                onSave = {},
                onDismiss = {},
            )
        }
    }
}
