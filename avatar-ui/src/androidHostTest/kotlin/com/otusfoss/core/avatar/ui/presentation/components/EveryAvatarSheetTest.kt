package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.otusfoss.core.avatar.ui.presentation.EveryAvatarEdit
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class EveryAvatarSheetTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theEditorShowsNothingForWithoutAddresses() {
        var emails by mutableStateOf(listOf("jdoe@example.org"))
        compose.setContent { EveryAvatarSheet(edit(emails)) {} }
        compose.onNodeWithText("Every address").assertExists()

        emails = emptyList()

        compose.onNodeWithText("Every address").assertDoesNotExist()
    }

    private fun edit(emails: List<String>) =
        EveryAvatarEdit(emails, null, null, { emptyList() }, { ChipAvatar("J", 1) }) { _, _ -> }
}
