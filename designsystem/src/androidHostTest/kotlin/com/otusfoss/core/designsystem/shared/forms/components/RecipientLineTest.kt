package com.otusfoss.core.designsystem.shared.forms.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.TextRange
import com.otusfoss.core.designsystem.screenshot.ROBOLECTRIC_DEFAULT_DEVICE
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.Recipient
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertEquals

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
    fun aLineThatNeverFoldsKeepsItsField() {
        compose.setContent { RecipientLine("To", people, input, {}) }
        compose.onNodeWithContentDescription("To").assertIsDisplayed()
        compose.onNodeWithText("more", substring = true).assertDoesNotExist()
    }

    @Test
    fun aLongLineFoldsPastItsLimit() {
        compose.setContent { RecipientLine("To", people, input, {}, collapsedAfter = 1) }
        compose.onNodeWithText("+2 more").assertIsDisplayed()
        compose.onNodeWithContentDescription("To").assertDoesNotExist()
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
    fun aLineBeingTypedInKeepsItsFieldPastTheLimit() {
        var shown by mutableStateOf(people.take(2))
        compose.setContent { RecipientLine("To", shown, input, {}, collapsedAfter = 1) }
        compose.onNodeWithContentDescription("To").performClick()
        shown = people
        compose.onNodeWithContentDescription("To").assertIsFocused()
        compose.onNodeWithText("more", substring = true).assertDoesNotExist()
    }

    @Test
    fun anAddressTakenBackOpensAFoldedLineAndIsEditedFromItsEnd() {
        var text by mutableStateOf("")
        var commits = 0
        val focus = FocusRequester()
        compose.setContent {
            RecipientLine("To", people, AddressInput(text, { text = it }, { commits++ }, {}), {
                text = "ada@example.co"
            }, collapsedAfter = 1, focus = focus)
        }
        compose.onNodeWithText("Grace Hopper").performClick()
        compose.runOnIdle { focus.requestFocus() }
        compose.onNodeWithContentDescription("To").performTextInput("m")
        compose.runOnIdle {
            assertEquals("ada@example.com", text)
            assertEquals(0, commits, "The field appearing must not turn the text into a chip")
        }
    }
}
