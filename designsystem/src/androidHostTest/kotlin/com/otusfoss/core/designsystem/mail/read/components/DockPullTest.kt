package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_forum
import com.otusfoss.core.designsystem.resources.symbol_key
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-mdpi")
class DockPullTest {
    @get:Rule
    val compose = createComposeRule()

    private var open by mutableStateOf<String?>(null)
    private val opened = mutableListOf<Any>()
    private val ran = mutableListOf<String>()
    private lateinit var pull: DockPull
    private var pageTravel = Offset.Zero
    private var slop = 0f

    @Test
    fun theCardsTopKeepsUpWithTheFingerWhileTheWordHoldsStill() {
        show()
        val card = top(CARD)
        val word = compose.onNodeWithText(WORD).getUnclippedBoundsInRoot()
        hold(WORD) { moveBy(Offset(0f, -(slop + 60f))) }
        assertClose(card - 60.dp.value, top(CARD))
        assertEquals(word, compose.onNodeWithText(WORD).getUnclippedBoundsInRoot())
        assertEquals("messages", pull.held)
        assertEquals(emptyList<Any>(), opened)
        hold(WORD) { moveBy(Offset(0f, -40f)) }
        assertClose(card - 100.dp.value, top(CARD))
        hold(WORD) { moveBy(Offset(0f, 70f)) }
        assertClose(card - 30.dp.value, top(CARD))
    }

    @Test
    fun lettingGoFarEnoughOpensAsATapDoes() {
        show()
        slowly(WORD, up = 90f)
        assertEquals(listOf<Any>("messages"), opened)
        assertNull(pull.held)
        compose.onNodeWithText(DemoRead.thread[0].preview).assertIsDisplayed()
    }

    @Test
    fun aShortPullGoesBack() {
        show()
        val card = top(CARD)
        slowly(WORD, up = 30f)
        assertNothingOpened(card)
    }

    @Test
    fun pullingBackDownCancels() {
        show()
        val card = top(CARD)
        compose.onNodeWithText(WORD).performTouchInput {
            down(center)
            repeat(10) { moveBy(Offset(0f, -20f), STEP) }
            repeat(10) { moveBy(Offset(0f, 18f), STEP * 8) }
            up()
        }
        compose.waitForIdle()
        assertNothingOpened(card)
    }

    @Test
    fun aFlickUpOpensAfterAShortWay() {
        show()
        compose.onNodeWithText(WORD).performTouchInput {
            down(center)
            repeat(4) { moveBy(Offset(0f, -12f), 8L) }
            up()
        }
        compose.waitForIdle()
        assertEquals(listOf<Any>("messages"), opened)
    }

    @Test
    fun aDragSidewaysOrDownStaysThePages() {
        show()
        compose.onNodeWithText(WORD).performTouchInput {
            down(center)
            repeat(5) { moveBy(Offset(-20f, -8f), STEP) }
            up()
        }
        compose.waitForIdle()
        assertTrue(pageTravel.x < -50f, "the page did not get the sideways drag: $pageTravel")
        pageTravel = Offset.Zero
        compose.onNodeWithText(WORD).performTouchInput {
            down(center)
            repeat(5) { moveBy(Offset(0f, 20f), STEP) }
            up()
        }
        compose.waitForIdle()
        assertTrue(pageTravel.y > 50f, "the page did not get the drag down: $pageTravel")
        assertEquals(emptyList<Any>(), opened)
    }

    @Test
    fun anOpenPartLeavesAnUpwardDragToThePage() {
        open = "messages"
        show()
        slowly(WORD, up = 90f)
        assertEquals(emptyList<Any>(), opened)
        assertTrue(pageTravel.y < -50f, "the page did not get the drag: $pageTravel")
    }

    @Test
    fun aPullThatStartsOnAButtonOpensTheEntryAndRunsNothing() {
        show()
        slowly("Copy", up = 90f)
        assertEquals(listOf<Any>("reply"), opened)
        assertEquals(emptyList<String>(), ran)
        compose.onNodeWithText(REPLY).assertIsDisplayed()
    }

    @Test
    fun aPartUnderTheItemGrowsWithTheFinger() {
        show()
        val card = top(CARD)
        val title = compose.onNodeWithText(TITLE).getUnclippedBoundsInRoot()
        hold(TITLE) { moveBy(Offset(0f, -(slop + 20f))) }
        assertClose(card - 20f, top(CARD))
        assertEquals(title, compose.onNodeWithText(TITLE).getUnclippedBoundsInRoot())
    }

    @Test
    fun aPartWithNothingOnTheCardOpensOnRelease() {
        show()
        val card = top(CARD)
        hold(DAY) { moveBy(Offset(0f, -(slop + 80f))) }
        assertClose(card, top(CARD))
        assertEquals(emptyList<Any>(), opened)
        compose.onNodeWithText(DAY).performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(listOf<Any>("sheet"), opened)
    }

    private fun show() =
        compose.setContent {
            slop = LocalViewConfiguration.current.touchSlop
            Page { Dock() }
        }

    /** A finger goes down on [text], if it is not down yet, and moves as [gesture] says. */
    private fun hold(
        text: String,
        gesture: TouchInjectionScope.() -> Unit,
    ) {
        compose.onNodeWithText(text).performTouchInput {
            if (currentPosition() == null) down(center)
            gesture()
        }
        compose.waitForIdle()
    }

    /** A drag [up] past the slop that stops before the finger lifts, so it is no flick. */
    private fun slowly(
        text: String,
        up: Float,
    ) {
        compose.onNodeWithText(text).performTouchInput {
            down(center)
            moveBy(Offset(0f, -(slop + up)), STEP)
            repeat(5) { moveBy(Offset.Zero, STEP) }
            up()
        }
        compose.waitForIdle()
    }

    private fun top(tag: String): Float =
        compose
            .onNodeWithTag(tag)
            .getUnclippedBoundsInRoot()
            .top.value

    private fun assertClose(
        expected: Float,
        actual: Float,
    ) = assertTrue(abs(expected - actual) <= 1.5f, "expected $expected, was $actual")

    private fun assertNothingOpened(card: Float) {
        assertEquals(emptyList<Any>(), opened)
        assertNull(pull.held)
        assertClose(card, top(CARD))
        compose.onNodeWithText(DemoRead.thread[0].preview).assertDoesNotExist()
    }

    /** A page under the card, which gets the drags the card leaves alone. */
    @Composable
    private fun Page(card: @Composable () -> Unit) =
        Box(
            Modifier.fillMaxSize().pointerInput(Unit) { trackPage { pageTravel += it } },
            contentAlignment = Alignment.BottomCenter,
        ) { card() }

    @Composable
    private fun Dock() {
        pull =
            rememberDockPull {
                opened += it
                open = it as String
            }
        val shown = pull.held ?: open
        Box(Modifier.padding(bottom = 80.dp).testTag(CARD)) {
            MailDock({ 0f }, pull = pull) { Content(shown) }
        }
    }

    @Composable
    private fun Content(shown: Any?) =
        Column {
            MailItemPart(shown == "reply") { MailItemText(REPLY) }
            MailItem(
                Res.drawable.symbol_key,
                TITLE,
                Modifier.pullsOpen("reply".takeIf { open != it }),
                action = UiAction("Copy") { ran += "copy" },
            )
            DockSlot(DemoRead.thread.takeIf { shown == "messages" }, { "messages" }) {
                ThreadList(it, current = 0, onSelect = {})
            }
            MailWords(
                listOf(
                    MailWord(
                        "messages",
                        Res.drawable.symbol_forum,
                        WORD,
                        pulls = "messages".takeIf { open != it },
                    ) {},
                    MailWord("day", Res.drawable.symbol_forum, DAY, pulls = "sheet".takeIf { open != it }) {},
                ),
            )
        }

    private companion object {
        const val CARD = "card"
        const val TITLE = "638 241"
        const val REPLY = "550 5.1.1 The account does not exist."
        const val WORD = "5 messages"
        const val DAY = "Fri 29 Jan"
        const val STEP = 100L
    }
}
