package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ThemeCardTest {
    @get:Rule
    val compose = createComposeRule()

    /** Only the outline shows the selection, so the semantics must say it. */
    @Test
    fun screenReadersHearWhichThemeIsSelected() {
        compose.setContent {
            OtusTheme {
                Column {
                    ThemeCard("Otus", OtusPalette.Otus, selected = true, onClick = {})
                    ThemeCard("Ink", OtusPalette.Otus, selected = false, onClick = {})
                }
            }
        }
        val isRadioButton = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

        compose.onNodeWithText("Otus").assertIsSelected().assert(isRadioButton)
        compose.onNodeWithText("Ink").assertIsNotSelected().assert(isRadioButton)
    }
}
