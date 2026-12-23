package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.avatar.ui.presentation.AvatarDraft
import com.otusfoss.core.avatar.ui.presentation.AvatarKind
import com.otusfoss.core.avatar.ui.presentation.PhotoSource
import com.otusfoss.core.avatar.ui.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The choices under each kind of avatar. */
@RunWith(RobolectricTestRunner::class)
class AvatarChoicesScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val draft = AvatarDraft(AvatarKind.Photo, "Blue", "AL")

    @Test
    fun photo() = shot("avatar_choices_photo", draft, canPick = true)

    @Test
    fun websiteOnly() = shot("avatar_choices_website", draft.copy(source = PhotoSource.Website), canPick = false)

    @Test
    fun icon() = shot("avatar_choices_icon", draft.copy(kind = AvatarKind.Icon, color = "Teal", icon = "work"))

    @Test
    fun lettersInACustomColor() =
        shot("avatar_choices_letters_custom", draft.copy(kind = AvatarKind.Letters, color = "#C2185B"))

    private fun shot(
        name: String,
        draft: AvatarDraft,
        canPick: Boolean = false,
    ) = compose.screenshot(name) { AvatarChoices(draft, "example.org", {}, onPickPhoto = if (canPick) ({}) else null) }
}
