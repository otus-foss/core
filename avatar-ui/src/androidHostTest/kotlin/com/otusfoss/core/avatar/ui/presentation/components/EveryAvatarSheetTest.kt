package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.avatar.AvatarImage
import com.otusfoss.core.avatar.AvatarOrigin
import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.avatar.ui.presentation.DemoAvatars
import com.otusfoss.core.avatar.ui.presentation.EveryAvatarEdit
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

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

    @Test
    fun savingTheShownPhotoGivesItToEveryAddress() {
        val png = AvatarImage(byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte()))
        val shown = ResolvedAvatar(DemoAvatars.generated().fallback, png, AvatarOrigin.Contact)
        var saved: Pair<List<String>, ContactAvatar?>? = null
        compose.setContent {
            EveryAvatarSheet(edit(BOTH, shown) { emails, avatar -> saved = emails to avatar }) {}
        }

        compose.onNodeWithText("Save").performClick()

        compose.runOnIdle {
            assertEquals(BOTH, saved?.first)
            assertEquals("image/png", (saved?.second as ContactAvatar.Photo).mediaType)
        }
    }

    @Test
    fun addressesOnOneCardKeepTheirAvatarTogether() {
        var saved: List<String>? = null
        val icon = DemoAvatars.styled(DemoAvatars.iconStyle)
        compose.setContent {
            EveryAvatarSheet(edit(BOTH, icon, shared = BOTH) { emails, _ -> saved = emails }) {}
        }
        compose.onNodeWithText("Save").performClick()

        compose.onNodeWithText(BOTH.last()).performClick()
        compose.onNodeWithText("Keep all").performClick()

        compose.runOnIdle { assertEquals(emptyList(), saved) }
    }

    /** An edit of [emails] that replaces the avatars of the [shared] ones, which are on one card. */
    private fun edit(
        emails: List<String>,
        shown: ResolvedAvatar? = null,
        shared: List<String> = emptyList(),
        saveAll: (List<String>, ContactAvatar?) -> Unit = { _, _ -> },
    ) = EveryAvatarEdit(
        emails,
        shown,
        pickPhoto = null,
        replaced = { shared },
        avatarOf = { ChipAvatar("J", 1) },
        sharedCards = { listOf(shared.toSet()) },
        saveAll = saveAll,
    )

    private companion object {
        val BOTH = listOf("jdoe@example.org", "jane@example.org")
    }
}
