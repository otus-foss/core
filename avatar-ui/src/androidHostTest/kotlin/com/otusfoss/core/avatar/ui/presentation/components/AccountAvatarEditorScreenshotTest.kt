package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performClick
import com.otusfoss.core.avatar.ui.presentation.DemoAvatars
import com.otusfoss.core.avatar.ui.presentation.accountEdit
import com.otusfoss.core.avatar.ui.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/**
 * The question the editor of every address's avatar asks when the new avatar would replace one an
 * address already has. `own_avatar_editor_account` shows the editor itself.
 */
@RunWith(RobolectricTestRunner::class)
class AccountAvatarEditorScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val edit = DemoAvatars.state(photos = false).accountEdit(DemoAvatars.account)

    @Test
    fun replaceQuestion() =
        compose.screenScreenshot("account_avatar_editor_replace", act = {
            onNode(hasContentDescription("Save") and hasClickAction()).performClick()
        }) { AccountAvatarEditor(edit) {} }
}
