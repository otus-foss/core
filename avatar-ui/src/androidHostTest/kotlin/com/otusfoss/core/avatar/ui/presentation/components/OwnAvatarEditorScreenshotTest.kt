package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.avatar.ui.presentation.DemoAvatars
import com.otusfoss.core.avatar.ui.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The own-avatar editor for one address, and for every address of the account. */
@RunWith(RobolectricTestRunner::class)
class OwnAvatarEditorScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun oneAddress() = shot("own_avatar_editor_address", "countess@example.org")

    @Test
    fun everyAddress() = shot("own_avatar_editor_every", email = null)

    private fun shot(
        name: String,
        email: String?,
    ) {
        val avatars = DemoAvatars.state()
        compose.screenScreenshot(name) { OwnAvatarEditor(avatars, listOf(DemoAvatars.account), email, onDismiss = {}) }
    }
}
