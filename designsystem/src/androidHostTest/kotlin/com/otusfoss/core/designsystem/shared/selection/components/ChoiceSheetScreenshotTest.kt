package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_archive
import com.otusfoss.core.designsystem.resources.symbol_delete
import com.otusfoss.core.designsystem.resources.symbol_flag
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.theme.typography.AppFont
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class ChoiceSheetScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val formats = listOf("Device format", "31.12.2024", "12/31/2024", "2024-12-31")

    @Test
    fun withDefaultAndFootnote() =
        compose.screenScreenshot("choice_sheet_default") {
            ChoiceSheet(
                "Date format",
                ChoiceOptions(formats, selected = "2024-12-31", default = "Device format"),
                row = { ChoiceRow(it, detail = "Uses the phone's region".takeIf { _ -> it == "Device format" }) },
                onSelect = {},
                onDismiss = {},
                footnote = "Message lists and headers use this format.",
            )
        }

    @Test
    fun withIcons() =
        compose.screenScreenshot("choice_sheet_icons") {
            val icons = mapOf("Archive" to Res.drawable.symbol_archive, "Delete" to Res.drawable.symbol_delete)
            ChoiceSheet(
                "Swipe left",
                ChoiceOptions(listOf("Archive", "Delete", "Flag"), selected = "Delete"),
                row = { ChoiceRow(it, icon = icons[it] ?: Res.drawable.symbol_flag) },
                onSelect = {},
                onDismiss = {},
            )
        }

    @Test
    fun withFonts() =
        compose.screenScreenshot("choice_sheet_fonts") {
            ChoiceSheet(
                "Font",
                ChoiceOptions(AppFont.entries, selected = AppFont.FigtreeRounded, default = AppFont.System),
                row = { ChoiceRow(it.name, font = it) },
                onSelect = {},
                onDismiss = {},
            )
        }

    @Test
    fun withPeopleAndKeywords() =
        compose.screenScreenshot("choice_sheet_people") {
            val people = mapOf("ada@example.com" to "Ada Lovelace", "grace@example.com" to "Grace Hopper")
            ChoiceSheet(
                "Send from",
                ChoiceOptions(people.keys.toList(), selected = "ada@example.com"),
                row = { address ->
                    val name = people.getValue(address)
                    val avatar = if (address.startsWith("ada")) DemoPeople.ada else DemoPeople.grace
                    ChoiceRow(name, detail = address, person = NamedAvatar(name, avatar), keyword = "From")
                },
                onSelect = {},
                onDismiss = {},
            )
        }

    @Test
    fun searchNarrowsTheOptions() {
        compose.setContent {
            val options = ChoiceOptions(listOf("Receipts", "Travel"), "Travel")
            ChoiceSheet("Move to folder", options, { ChoiceRow(it) }, {}, {}, search = "Search folders")
        }
        compose.onNode(hasSetTextAction()).performTextInput("rec")
        compose.onNodeWithText("Receipts").assertExists()
        compose.onNodeWithText("Travel").assertDoesNotExist()
    }

    @Test
    fun optionsThatOpenMore() =
        compose.screenScreenshot("choice_sheet_opens") {
            ChoiceSheet(
                "Swipe right",
                ChoiceOptions(listOf("Archive", "Move to folder…", "Label as Travel"), selected = "Label as Travel"),
                row = { ChoiceRow(it, opens = it != "Archive") },
                onSelect = {},
                onDismiss = {},
            )
        }

    @Test
    fun searchAsAPage() =
        compose.screenScreenshot("choice_sheet_search") {
            SheetFrame("Swipe right", {}) {
                ChoiceSheet(
                    "Move to folder",
                    ChoiceOptions(listOf("Receipts", "Receipts / Amazon", "Travel"), selected = "Receipts"),
                    row = { ChoiceRow(it, icon = Res.drawable.symbol_folder) },
                    onSelect = {},
                    onDismiss = {},
                    search = "Search folders",
                )
            }
        }

    @Test
    fun choosingReportsTheOption() {
        val chosen = mutableListOf<String>()
        compose.setContent {
            ChoiceSheet("Theme", ChoiceOptions(listOf("Ink", "Slate"), "Ink"), { ChoiceRow(it) }, { chosen += it }, {})
        }
        compose.onNodeWithText("Slate").performClick()
        assertEquals(listOf("Slate"), chosen)
    }
}
