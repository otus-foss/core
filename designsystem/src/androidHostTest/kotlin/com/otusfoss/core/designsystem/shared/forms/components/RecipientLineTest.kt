package com.otusfoss.core.designsystem.shared.forms.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.height
import com.otusfoss.core.designsystem.screenshot.ROBOLECTRIC_DEFAULT_DEVICE
import com.otusfoss.core.designsystem.shared.forms.elements.FormRowStyle
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.Recipient
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = ROBOLECTRIC_DEFAULT_DEVICE)
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class RecipientLineTest {
    @get:Rule
    val compose = createComposeRule()

    private val input = AddressInput("", {}, {}, {})
    private val people =
        listOf("Grace Hopper", "Ada Lovelace", "Alan Turing").map { Recipient(it, ChipAvatar(it.take(1), 1), it) }

    @Test
    fun aLineShowsEveryoneAndItsField() {
        compose.setContent { RecipientLine("To", people, input, {}) }
        people.forEach { compose.onNodeWithText(it.name).assertIsDisplayed() }
        compose.onNodeWithContentDescription("To").assertIsDisplayed()
    }

    @Test
    @GraphicsMode(GraphicsMode.Mode.NATIVE)
    fun aFullLineTakesARowForTheNextNameOnlyWhileItIsTyped() {
        compose.setContent {
            Box(Modifier.testTag(LINE)) {
                RecipientLine("To", listOf(Recipient(LONG_NAME, people[0].avatar, LONG_NAME)), input, {})
            }
        }
        val height = { compose.onNodeWithTag(LINE).getUnclippedBoundsInRoot().height }
        assertEquals(FormRowStyle.Compact.minHeight, height())

        compose.onNodeWithTag(LINE).performTouchInput { click(centerLeft) }

        compose.onNodeWithContentDescription("To").assertIsFocused()
        assertTrue(height() > FormRowStyle.Compact.minHeight)
    }

    @Test
    fun anUnfinishedAddressNamesItsProblemAndStaysInTheField() {
        compose.setContent {
            RecipientLine("To", people.take(1), AddressInput("ruby@", {}, {}, {}), {}, problem = PROBLEM)
        }
        compose
            .onNodeWithContentDescription(
                "To",
            ).assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, PROBLEM))
        compose.onNodeWithContentDescription("To").performClick().assertIsFocused()
    }

    @Test
    fun theFoldedLineReadsAsOneButton() {
        var unfolded = false
        compose.setContent {
            FoldedRecipients(
                "To",
                "Grace, Ada and 3 others",
                { unfolded = true },
                hidden = "1 in Bcc",
            )
        }
        compose.onNodeWithContentDescription("To Grace, Ada and 3 others, 1 in Bcc").performClick()
        assertTrue(unfolded)
    }

    @Test
    fun textPutIntoTheFieldHasTheCursorAtItsEnd() {
        var typed by mutableStateOf("")
        compose.setContent { RecipientLine("To", people, AddressInput(typed, { typed = it }, {}, {}), {}) }

        compose.runOnIdle { typed = "Grace Hopper" }

        val end = TextRange("Grace Hopper".length)
        compose
            .onNodeWithContentDescription("To")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.TextSelectionRange, end))
    }

    @Test
    fun anAddressTakenBackIsEditedFromItsEnd() {
        var text by mutableStateOf("")
        var commits = 0
        val focus = FocusRequester()
        compose.setContent {
            RecipientLine("To", people, AddressInput(text, { text = it }, { commits++ }, {}), {
                text = "ada@example.co"
            }, focus = focus)
        }
        compose.onNodeWithText("Grace Hopper").performClick()
        compose.runOnIdle { focus.requestFocus() }
        compose.onNodeWithContentDescription("To").performTextInput("m")
        compose.runOnIdle {
            assertEquals("ada@example.com", text)
            assertEquals(0, commits, "The field appearing must not turn the text into a chip")
        }
    }

    @Test
    fun anAddressPutBehindAnUnfinishedOneTakesTheCursor() {
        var typed by mutableStateOf("eli")
        compose.setContent { RecipientLine("To", people, AddressInput(typed, { typed = it }, {}, {}), {}) }
        val field = compose.onNodeWithContentDescription("To")
        field.performSemanticsAction(SemanticsActions.SetSelection) { it(1, 1, false) }

        compose.runOnIdle { typed = "eli ada@example.org" }

        val end = TextRange("eli ada@example.org".length)
        field.assert(SemanticsMatcher.expectValue(SemanticsProperties.TextSelectionRange, end))
    }

    @Test
    fun aLongAddressScrollsBehindAFade() {
        compose.setContent { RecipientLine("To", people, AddressInput("ruby@example.org", {}, {}, {}), {}) }
        compose
            .onNode(
                SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange),
                useUnmergedTree = true,
            ).assertExists()
    }

    private companion object {
        const val LINE = "line"

        /** Fills a row on its own. */
        const val LONG_NAME = "Augusta Ada King-Noel, Countess of Lovelace"
        const val PROBLEM = "Finish this address to send"
    }
}
