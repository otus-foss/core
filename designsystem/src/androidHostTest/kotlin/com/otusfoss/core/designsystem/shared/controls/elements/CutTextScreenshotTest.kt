package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.mail.folders.elements.DestinationPill
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.components.SegmentedToggle
import com.otusfoss.core.designsystem.shared.feedback.components.InfoStrip
import com.otusfoss.core.designsystem.shared.feedback.elements.Toast
import com.otusfoss.core.designsystem.shared.input.elements.SearchField
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.rows.components.AccountGroupRow
import com.otusfoss.core.designsystem.shared.rows.components.DetailLine
import com.otusfoss.core.designsystem.shared.rows.components.DetailRows
import com.otusfoss.core.designsystem.shared.rows.components.SummaryRow
import com.otusfoss.core.designsystem.shared.rows.elements.Caption
import com.otusfoss.core.designsystem.shared.settings.components.SettingToggleRow
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

private const val PILL = "Move to Exhibitions and loans"
private const val CHIP = "Everything from the west gallery"
private const val STRIP = "Two messages wait for the network"
private const val STRIP_NOTE = "They leave as soon as you are online again"
private const val TOAST =
    "The message to the west gallery could not leave because its server refused the attached catalogue proofs twice"
private const val CARD = "Proofs of the spring catalogue"
private const val CARD_NOTE = "Bartholomew Baum-Oberholzer, yesterday"
private const val ACCOUNT = "bartholomew@exhibitions.studio.test"
private const val SEARCH = "Search in every folder and account"
private const val OPTION = "Only from people I know"
private const val CAPTION = "Folders you moved mail to in the last days"
private const val DETAIL = "Delivered through"
private const val TOGGLE = "Photos from all accounts and address books"

/** Labels on narrow controls fade at their cut end. Notes and rows, which can grow, wrap. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w240dp-h892dp-xhdpi")
class CutTextScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun longWordsFadeOrWrap() {
        compose.screenshot("cut_text") { LongWords() }

        listOf(PILL, CHIP, STRIP, STRIP_NOTE, TOAST, CARD, CARD_NOTE, ACCOUNT, SEARCH, OPTION)
            .forEach(compose::assertFades)
        listOf(CAPTION, DETAIL, TOGGLE).forEach(compose::assertWraps)
    }

    @Composable
    private fun LongWords() =
        Column(Modifier.width(200.dp).padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Labels()
            Notes()
            Caption(CAPTION)
            DetailRows(listOf(DetailLine(DETAIL) { Text("mx.studio.test") }))
            SettingToggleRow(TOGGLE, checked = true, onCheckedChange = {})
        }

    @Composable
    private fun Labels() {
        DestinationPill(PILL, Res.drawable.symbol_folder, onClick = {})
        Chip(CHIP, onClick = {})
        SegmentedToggle(listOf("Everyone", OPTION), selected = 0, onSelect = {})
        SearchField("", onValueChange = {}, SEARCH)
    }

    @Composable
    private fun Notes() {
        InfoStrip(Res.drawable.symbol_folder, STRIP, STRIP_NOTE, action = null)
        Toast(TOAST, action = null, remaining = null)
        SummaryRow(CARD, CARD_NOTE)
        AccountGroupRow(ACCOUNT, ChipAvatar("B", colorIndex = 0), expanded = false, onExpandedChange = {})
    }
}
