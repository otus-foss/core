package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.avatar.AvatarImage
import com.otusfoss.core.avatar.AvatarMark
import com.otusfoss.core.avatar.AvatarOrigin
import com.otusfoss.core.avatar.AvatarStyle
import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.OwnAvatars
import com.otusfoss.core.avatar.ResolvedAvatar
import com.otusfoss.core.avatar.generatedAvatar
import com.otusfoss.core.avatar.ui.presentation.DemoAvatars
import com.otusfoss.core.avatar.ui.presentation.EveryAvatarEdit
import com.otusfoss.core.avatar.ui.presentation.OwnAccount
import com.otusfoss.core.avatar.ui.presentation.OwnAddress
import com.otusfoss.core.avatar.ui.presentation.OwnAvatarsState
import com.otusfoss.core.avatar.ui.presentation.everyEdit
import com.otusfoss.core.avatar.ui.presentation.ownAddresses
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class EveryAvatarSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private val work = OwnAccount("work", "Ruby Stein", listOf("team@example.org"))
    private val club = OwnAccount("club", "Noor Haddad", listOf("team@example.org"))

    @Test
    fun theEditorShowsNothingForWithoutAddresses() {
        var accounts by mutableStateOf(listOf(work))
        compose.setContent { EveryAvatarSheet(edit(accounts.ownAddresses())) {} }
        compose.onNodeWithText("Every address").assertExists()

        accounts = emptyList()

        compose.onNodeWithText("Every address").assertDoesNotExist()
    }

    @Test
    fun savingTheShownPhotoGivesItToEveryAddress() {
        val png = AvatarImage(byteArrayOf(0x89.toByte(), 'P'.code.toByte(), 'N'.code.toByte(), 'G'.code.toByte()))
        val shown = ResolvedAvatar(DemoAvatars.generated().fallback, png, AvatarOrigin.Contact)
        var saved: Pair<List<OwnAddress>, ContactAvatar?>? = null
        compose.setContent {
            EveryAvatarSheet(edit(BOTH, shown) { addresses, avatar -> saved = addresses to avatar }) {}
        }

        compose.onNodeWithText("Save").performClick()

        compose.runOnIdle {
            assertEquals(BOTH, saved?.first)
            assertEquals("image/png", (saved?.second as ContactAvatar.Photo).mediaType)
        }
    }

    @Test
    fun addressesOnOneCardKeepTheirAvatarTogether() {
        var saved: List<OwnAddress>? = null
        val icon = DemoAvatars.styled(DemoAvatars.iconStyle)
        compose.setContent {
            EveryAvatarSheet(edit(BOTH, icon, shared = BOTH) { addresses, _ -> saved = addresses }) {}
        }
        compose.onNodeWithText("Save").performClick()

        compose.onNodeWithText(BOTH.last().email).performClick()
        compose.onNodeWithText("Keep all").performClick()

        compose.runOnIdle { assertEquals(emptyList(), saved) }
    }

    @Test
    fun keepingTheAvatarOfOneAccountStillSavesTheOtherWithTheSameAddress() {
        val server = StyledAvatars(styled = setOf("club" to "team@example.org"))
        show(server) { listOf(work, club) }

        tap("Save")
        compose.onNodeWithText("Noor Haddad").assertDoesNotExist()
        tap("team@example.org")
        tap("Keep all")

        assertEquals(listOf("work" to "team@example.org"), server.writes)
    }

    @Test
    fun twoRowsOfOneAddressSayWhichAccountTheyAre() {
        val both = listOf(work, club).ownAddresses()
        val icon = DemoAvatars.styled(DemoAvatars.iconStyle)
        compose.setContent { EveryAvatarSheet(edit(both, icon, shared = both)) {} }

        tap("Save")

        compose.onNodeWithText("Ruby Stein").assertExists()
        compose.onNodeWithText("Noor Haddad").assertExists()
    }

    @Test
    fun anAddressStillBeingLookedUpIsAskedAbout() {
        val grace = OwnAccount("grace", "Grace Ito", listOf("grace@example.org"))
        val server = StyledAvatars(slow = setOf("grace" to "grace@example.org"))
        show(server) { listOf(work, grace) }

        tap("Save")
        compose.onNodeWithText("Replace 1 avatar?").assertExists()
        tap("grace@example.org")
        tap("Keep all")

        assertEquals(listOf("work" to "team@example.org"), server.writes)
    }

    @Test
    fun theQuestionOutlivesAnAddressThatGoesAway() {
        val both = work.copy(addresses = listOf("team@example.org", "alias@example.org"))
        var accounts by mutableStateOf(listOf(both))
        show(StyledAvatars(styled = setOf("work" to "alias@example.org"))) { accounts }
        tap("Save")

        accounts = listOf(work)

        compose.onNodeWithText("alias@example.org").assertExists()
    }

    private fun show(
        server: OwnAvatars,
        accounts: () -> List<OwnAccount>,
    ) {
        val state = OwnAvatarsState(server, photos = null, CoroutineScope(Dispatchers.Unconfined))
        state.load(accounts())
        compose.setContent { EveryAvatarSheet(state.everyEdit(accounts())) {} }
    }

    private fun tap(text: String) {
        compose.onNode(hasText(text) and hasClickAction()).performClick()
        compose.waitForIdle()
    }

    /** An edit of [addresses] that replaces the avatars of the [shared] ones, which are on one card. */
    private fun edit(
        addresses: List<OwnAddress>,
        shown: ResolvedAvatar? = null,
        shared: List<OwnAddress> = emptyList(),
        saveAll: (List<OwnAddress>, ContactAvatar?) -> Unit = { _, _ -> },
    ) = EveryAvatarEdit(
        addresses,
        shown,
        pickPhoto = null,
        replaced = { shared },
        avatarOf = { ChipAvatar("J", 1) },
        sharedCards = { listOf(shared.toSet()) },
        saveAll = saveAll,
    )

    private companion object {
        val BOTH = listOf(OwnAccount("jane", "Jane", listOf("jdoe@example.org", "jane@example.org"))).ownAddresses()
    }
}

/** Gives each of [styled] an icon, never answers a lookup of [slow], and records the saves. */
private class StyledAvatars(
    private val styled: Set<Pair<String, String>> = emptySet(),
    private val slow: Set<Pair<String, String>> = emptySet(),
) : OwnAvatars {
    val writes = mutableListOf<Pair<String, String>>()

    override suspend fun avatar(
        accountKey: String,
        email: String,
        name: String,
    ): ResolvedAvatar {
        if (accountKey to email in slow) CompletableDeferred<Unit>().await()
        val style = AvatarStyle("Teal", AvatarMark.Icon("work")).takeIf { accountKey to email in styled }
        val fallback = generatedAvatar(name, email)
        return ResolvedAvatar(fallback, origin = style?.let { AvatarOrigin.Contact }, style = style)
    }

    override suspend fun save(
        accountKey: String,
        email: String,
        name: String,
        avatar: ContactAvatar?,
    ) {
        writes += accountKey to email
    }
}
