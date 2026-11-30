package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.otusfoss.core.avatar.ui.presentation.AccountAvatarEdit
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AccountAvatarEditorTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theEditorShowsNothingForAnAccountWithoutAddresses() {
        var emails by mutableStateOf(listOf("jdoe@example.org"))
        compose.setContent { AccountAvatarEditor(edit(emails)) {} }
        compose.onNodeWithText("All addresses of Jdoe").assertExists()

        emails = emptyList()

        compose.onNodeWithText("All addresses of Jdoe").assertDoesNotExist()
    }

    private fun edit(emails: List<String>) =
        AccountAvatarEdit("Jdoe", emails, null, null, { emptyList() }, { ChipAvatar("J", 1) }) { _, _ -> }
}
