package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_error
import com.otusfoss.core.designsystem.resources.symbol_forum
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.pages.components.BottomClearance
import com.otusfoss.core.designsystem.shared.pages.components.LocalBottomClearance
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.feedback.ToastTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-xhdpi")
class MailDockTest {
    @get:Rule
    val compose = createComposeRule()

    private val taps = mutableListOf<String>()
    private val clearance = BottomClearance()
    private var open by mutableStateOf(false)
    private var fold by mutableFloatStateOf(0f)

    @Test
    fun messages() {
        compose.screenshot("mail_dock_messages") { Dock { Messages() } }
        compose.onNodeWithText(DemoRead.thread[1].preview).performClick()
        assertEquals(listOf("message 1"), taps)
    }

    @Test
    fun messagesLight() =
        compose.screenshot("mail_dock_messages_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            Dock { Messages() }
        }

    @Test
    fun whatWasTappedStaysInPlaceWhileItsPartOpensAboveIt() {
        compose.setContent { Dock { Reply() } }
        val closed = compose.onNodeWithText(TITLE).getUnclippedBoundsInRoot()
        compose.onNodeWithText(REPLY).assertDoesNotExist()
        compose.onNodeWithText(TITLE).performClick()
        compose.waitForIdle()
        assertEquals(closed, compose.onNodeWithText(TITLE).getUnclippedBoundsInRoot())
        val reply = compose.onNodeWithText(REPLY).assertIsDisplayed().getUnclippedBoundsInRoot()
        assertTrue(reply.bottom <= closed.top, "the reply is not above its title")
    }

    @Test
    fun aFoldedDockIsGoneButKeepsItsRoomAndLetsToastsDown() {
        compose.setContent { Dock { Reply() } }
        val standing = compose.runOnIdle { clearance.height }
        assertTrue(standing > BAR, "toasts would cover the dock")
        fold = 1f
        compose.waitForIdle()
        compose.onNodeWithText(TITLE).assertIsNotDisplayed()
        assertEquals(0.dp, compose.runOnIdle { clearance.height })
        fold = 0f
        compose.waitForIdle()
        compose.onNodeWithText(TITLE).assertIsDisplayed()
        assertEquals(standing, compose.runOnIdle { clearance.height })
    }

    @Test
    @Config(qualifiers = "w640dp-h320dp-xhdpi")
    fun anOpenDockOnAShortScreenScrollsAndLeavesRoomForAToast() {
        compose.setContent { Dock { Messages() } }
        compose.onNodeWithText(WORD).assertIsDisplayed()
        val window = compose.onNodeWithText(WORD).getUnclippedBoundsInRoot()
        assertTrue(window.bottom <= SHORT_SCREEN - BAR && window.height > 0.dp)
        assertTrue(compose.runOnIdle { clearance.height } <= SHORT_SCREEN - ToastTokens.height)
    }

    @Composable
    private fun Dock(content: @Composable () -> Unit) =
        CompositionLocalProvider(LocalBottomClearance provides clearance) {
            Box(Modifier.fillMaxSize()) { Placed { content() } }
        }

    @Composable
    private fun BoxScope.Placed(content: @Composable () -> Unit) =
        MailDock(
            { fold },
            Modifier.align(Alignment.BottomCenter).padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = BAR),
        ) { content() }

    @Composable
    private fun Messages() =
        Column {
            ThreadList(
                DemoRead.thread,
                current = 3,
                onSelect = { taps += "message $it" },
                Modifier.weight(1f, fill = false),
            )
            MailWords(listOf(MailWord("messages", Res.drawable.symbol_forum, WORD) {}))
        }

    @Composable
    private fun Reply() =
        Column(Modifier.heightIn(max = 400.dp)) {
            MailItemPart(open) { MailItemText(REPLY) }
            MailItem(Res.drawable.symbol_error, TITLE, open = open) { open = !open }
        }

    private companion object {
        const val TITLE = "Not delivered to Anna Berg"
        const val REPLY = "550 5.1.1 The email account that you tried to reach does not exist."
        const val WORD = "5 messages"
        val BAR: Dp = 80.dp
        val SHORT_SCREEN: Dp = 320.dp
    }
}
