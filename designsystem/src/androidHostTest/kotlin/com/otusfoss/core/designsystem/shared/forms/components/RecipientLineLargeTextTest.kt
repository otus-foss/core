package com.otusfoss.core.designsystem.shared.forms.components

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.Recipient
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class RecipientLineLargeTextTest {
    @get:Rule
    val compose = createComposeRule()

    private val names = mapOf("Ruby Stein" to "RS", "Alexandra Rossi-Baumgartner" to "AR")

    @Test
    @Config(fontScale = 2f)
    fun largeTextGrowsAChipWithItsName() {
        val people = names.map { (name, initials) -> Recipient(name, ChipAvatar(initials, 1), name) }

        compose.screenshot("recipient_line_large_text") {
            RecipientLine("To", people, AddressInput("", {}, {}, {}), {})
        }

        names.keys.forEach { name ->
            val layouts = mutableListOf<TextLayoutResult>()
            compose
                .onNodeWithText(name, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
            // The long name may end early in its width, but no name is cut in height.
            val text = layouts.single()
            assertTrue(text.size.height >= text.multiParagraph.height, name)
        }
    }
}
