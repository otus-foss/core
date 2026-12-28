package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.avatar.AvatarMark
import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.avatar.ui.presentation.DemoAvatars
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertIs

@RunWith(RobolectricTestRunner::class)
class AvatarSheetTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aChoiceMadeBeforeTheAvatarLoadsStays() {
        var shown by mutableStateOf<ResolvedAvatar?>(null)
        var saved: ContactAvatar? = null
        compose.setContent {
            AvatarSheet("ada@example.org", "example.org", shown, pickPhoto = null, onSave = { saved = it }) {}
        }
        compose.onNodeWithText("Icon").performClick()

        shown = DemoAvatars.styled(DemoAvatars.lettersStyle)
        compose.onNodeWithText("Save").performClick()

        compose.runOnIdle { assertIs<AvatarMark.Icon>((saved as ContactAvatar.Styled).style.mark) }
    }

    @Test
    fun withWebsiteIconsOffAndNoPickerThereIsNoPhotoKind() {
        compose.setContent {
            CompositionLocalProvider(LocalWebsiteIcons provides false) {
                AvatarSheet("ada@example.org", "example.org", DemoAvatars.generated(), null, onSave = {}) {}
            }
        }
        compose.onNodeWithText("Icon").assertExists()
        compose.onNodeWithText("Photo").assertDoesNotExist()
        compose.onNodeWithText("Website icon").assertDoesNotExist()
    }
}
