package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.mail.folders.components.FolderName
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_flag
import com.otusfoss.core.designsystem.resources.symbol_inbox
import com.otusfoss.core.designsystem.resources.symbol_reply
import com.otusfoss.core.designsystem.resources.symbol_verified_user
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.Recipient
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class MailDetailsTest {
    @get:Rule
    val compose = createComposeRule()

    @Composable
    private fun Details(
        onPerson: (Int) -> Unit = {},
        onFolders: () -> Unit = {},
        onAdd: (() -> Unit)? = {},
    ) {
        Column(Modifier.width(372.dp)) {
            MailPeople("From", listOf(PEOPLE.first()), {}, date = "Oct 12, 2026, 09:14")
            MailPeople("To", PEOPLE.drop(1), onPerson)
            MailFolders(FOLDERS, onFolders, onAdd)
            MailMarks(listOf(Res.drawable.symbol_flag to "Flagged", Res.drawable.symbol_reply to "Answered"))
            MailDetail("Sent to", "announce@list.navy.test")
            MailDetail("Verified", "navy.test", icon = Res.drawable.symbol_verified_user)
        }
    }

    @Test
    fun dark() = compose.screenshot("mail_details") { Details() }

    @Test
    fun light() = compose.screenshot("mail_details_light", palette = ThemeChoice(ThemeBase.Light).palette) { Details() }

    /** The date takes a line of its own instead of cutting the sender's name. */
    @Test
    fun largeText() =
        compose.screenshot("mail_details_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                Details()
            }
        }

    @Test
    fun aTapNamesThePersonTheFoldersOrTheAddButton() {
        val taps = mutableListOf<String>()
        compose.setContent {
            OtusTheme { Details({ taps += "person $it" }, { taps += "folders" }, { taps += "add" }) }
        }
        compose.onNodeWithText(PEOPLE[2].name).performClick()
        compose.onNodeWithText("Invoices").performClick()
        compose.onNodeWithContentDescription("Add to a folder").performClick()
        assertEquals(listOf("person 1", "folders", "add"), taps)
    }

    @Test
    fun withoutRoomForAnotherFolderThereIsNoAddButton() {
        compose.setContent { OtusTheme { Details(onAdd = null) } }
        compose.onNodeWithContentDescription("Add to a folder").assertDoesNotExist()
    }

    private companion object {
        val PEOPLE =
            listOf(
                "Grace Hopper" to "GH",
                "Alex Doe" to "AD",
                "Radia Perlman" to "RP",
                "Katherine Johnson" to "KJ",
                "Margaret Knuth" to "MK",
            ).map { (name, initials) -> Recipient(name, ChipAvatar(initials, colorIndex = 1), name) }
        val FOLDERS =
            listOf(
                FolderName(listOf("Inbox"), color = null, system = true, icon = Res.drawable.symbol_inbox),
                FolderName(listOf("Finance", "Invoices"), FolderColor.Yellow, system = false),
            )
    }
}
