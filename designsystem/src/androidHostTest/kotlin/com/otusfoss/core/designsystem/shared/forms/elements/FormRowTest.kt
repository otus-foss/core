package com.otusfoss.core.designsystem.shared.forms.elements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.hasImeAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.forms.components.AddressInput
import com.otusfoss.core.designsystem.shared.forms.components.RecipientLine
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.Recipient
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.shared.settings.elements.ValueButton
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.editing.FormTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

/** A form like a new event's, at the design's width. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w412dp-h892dp-xhdpi")
class FormRowTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun anEventForm() = compose.screenshot("form_rows") { EventForm() }

    @Test
    fun anEventFormLight() =
        compose.screenshot("form_rows_light", palette = ThemeChoice(ThemeBase.Light).palette) { EventForm() }

    @Test
    fun anEventFormOnBlack() =
        compose.screenshot("form_rows_black", palette = ThemeChoice(ThemeBase.Black).palette) { EventForm() }

    @Test
    fun valuesGoBelowTheirLabelsWithLargeText() =
        compose.screenshot("form_rows_large_text") { EventForm(textScale = 2f) }

    @Test
    fun aLabelThatTakesItsOwnWidthSitsCloseToTheFirstChip() =
        compose.screenshot("form_recipients") {
            OnPage(width = 396.dp) {
                RecipientLine(
                    "To",
                    listOf("Nina Rossi" to "NR", "Eli Baum" to "EB").map { (name, initials) ->
                        Recipient(name, ChipAvatar(initials, 1), name)
                    },
                    AddressInput("", {}, {}, {}),
                    onChipClick = {},
                    modifier = Modifier.padding(horizontal = 8.dp),
                    style = FormRowStyle.Regular.copy(labelWidth = 0.dp),
                )
            }
        }

    @Test
    fun theValueLinesUpBesideTheLabelColumn() {
        compose.setContent { OtusTheme { DateRow() } }
        compose.onNodeWithText("Monday").assertLeftPositionInRootIsEqualTo(
            PageTokens.textInset + FormTokens.labelWidth + FormTokens.labelGap,
        )
    }

    @Test
    fun theValueStartsBelowTheLabelAtLargeText() {
        compose.setContent {
            val density = LocalDensity.current.density
            CompositionLocalProvider(LocalDensity provides Density(density, 2f)) { OtusTheme { DateRow() } }
        }
        compose.onNodeWithText("Monday").assertLeftPositionInRootIsEqualTo(PageTokens.textInset)
    }

    @Test
    fun theWholeSwitchRowSwitches() {
        compose.setContent {
            var on by remember { mutableStateOf(false) }
            OtusTheme { FormSwitchRow("All day", on, { on = it }) }
        }
        compose.onNodeWithContentDescription("All day").assertIsOff().performClick()
        compose.onNodeWithContentDescription("All day").assertIsOn()
    }

    @Test
    fun aFieldsKeyboardKeyIsNextUnlessItSaysOtherwise() {
        compose.setContent {
            OtusTheme {
                Column {
                    FormField("Title", "", {})
                    FormField("Location", "", {}, imeAction = ImeAction.Done)
                }
            }
        }

        compose.onNodeWithContentDescription("Title").assert(hasImeAction(ImeAction.Next))
        compose.onNodeWithContentDescription("Location").assert(hasImeAction(ImeAction.Done))
    }

    @Composable
    private fun DateRow() = FormRow("Date", style = FormRowStyle.Regular) { Text("Monday") }

    @Composable
    private fun EventForm(textScale: Float = 1f) =
        OnPage(width = 396.dp, textScale = textScale) {
            val row = Modifier.padding(horizontal = 8.dp)
            val style = FormRowStyle.Regular
            FormField("Title", "Pick up the prints", {}, row, style = style)
            FormSwitchRow("All day", checked = false, {}, row, style)
            FormRow("Date", row, style) { Value("Wednesday, 14 October") }
            Collapsible(expanded = true) { TimeRow(row, style) }
            FormField("Location", "Atlas Print Studio", {}, row, style = style)
            FormRow("Repeat", row, style) { Value("Never") }
            FormRow("Reminder", row, style) { Value("15 minutes before") }
        }

    @Composable
    private fun TimeRow(
        modifier: Modifier,
        style: FormRowStyle,
    ) = FormRow("Time", modifier, style) {
        Value("17:00")
        Text("to", style = panelTextStyle(), color = OtusColors.text2)
        Value("17:30")
    }

    @Composable
    private fun RowScope.Value(text: String) = ValueButton(text, text, {})
}
