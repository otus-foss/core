package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.theme.colors.FolderColor
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class SaveOnDoneChoiceSheetScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val details =
        mapOf("Always" to "Every mail", "In your contacts" to "Mail from your contacts", "Never" to "No mail")

    @Test
    fun withDetails() =
        compose.screenScreenshot("radio_choice_sheet") {
            ChoiceSheet(
                "Load images",
                ChoiceOptions(details.keys.toList(), selected = "In your contacts"),
                row = { ChoiceRow(it, details[it]) },
                onSelect = {},
                onDismiss = {},
                saveOnDone = SaveOnDone(),
            )
        }

    @Test
    fun withAnEndCheck() = compose.screenScreenshot("choice_sheet_check") { Calendars() }

    @Test
    fun withAnEndCheckLight() =
        compose.screenScreenshot("choice_sheet_check_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            Calendars()
        }

    @Composable
    private fun Calendars() {
        val calendars =
            mapOf("Work" to FolderColor.Blue, "Gallery" to FolderColor.Teal, "Personal" to FolderColor.Orange)
        ChoiceSheet(
            "Default calendar",
            ChoiceOptions(calendars.keys.toList(), selected = "Gallery"),
            row = { ChoiceRow(it, swatch = calendars[it]) },
            onSelect = {},
            onDismiss = {},
            saveOnDone = SaveOnDone(),
        )
    }

    @Test
    fun doneSavesThePickedOptionAndNothingBefore() {
        val saved = mutableListOf<String>()
        compose.setContent {
            ChoiceSheet(
                "Theme",
                ChoiceOptions(listOf("Ink", "Slate"), "Ink"),
                { ChoiceRow(it) },
                { saved += it },
                {},
                saveOnDone = SaveOnDone(),
            )
        }
        compose.onNodeWithText("Slate").performClick()
        assertTrue(saved.isEmpty(), "Picking saves nothing: $saved")
        compose.onNodeWithText("Done").performClick()
        compose.waitForIdle()
        assertEquals(listOf("Slate"), saved)
    }

    @Test
    fun aPickStaysOnItsOptionWhenTheOptionsChange() {
        val saved = mutableListOf<String>()
        var themes by mutableStateOf(listOf("Ink", "Slate"))
        compose.setContent {
            ChoiceSheet(
                "Theme",
                ChoiceOptions(themes, "Ink"),
                { ChoiceRow(it) },
                { saved += it },
                {},
                saveOnDone = SaveOnDone(),
            )
        }
        compose.onNodeWithText("Slate").performClick()
        themes = listOf("Ink", "Dune", "Slate")
        compose.waitForIdle()
        compose.onNodeWithText("Slate").assertIsSelected()
        themes = listOf("Ink", "Dune")
        compose.waitForIdle()
        compose.onNodeWithText("Ink").assertIsSelected()
        compose.onNodeWithText("Done").performClick()
        compose.waitForIdle()
        assertEquals(listOf("Ink"), saved)
    }

    private data class Theme(
        val name: String,
    )

    @Test
    fun aPickOfAnyOptionTypeSurvivesRestoringState() {
        val saved = mutableListOf<Theme>()
        val themes = listOf(Theme("Ink"), Theme("Slate"))
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            ChoiceSheet(
                "Theme",
                ChoiceOptions(themes, themes[0]),
                { ChoiceRow(it.name) },
                { saved += it },
                {},
                saveOnDone = SaveOnDone(),
            )
        }
        compose.onNodeWithText("Slate").performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Done").performClick()
        compose.waitForIdle()
        assertEquals(listOf(Theme("Slate")), saved)
    }

    @Test
    fun aRestoredPickStaysOnItsOptionWhenTheOptionsMoved() {
        val saved = mutableListOf<String>()
        // Not a state: the list changes only for the sheet that is restored.
        var themes = listOf("Ink", "Slate")
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            ChoiceSheet(
                "Theme",
                ChoiceOptions(themes, "Ink"),
                { ChoiceRow(it) },
                { saved += it },
                {},
                saveOnDone = SaveOnDone(),
            )
        }
        compose.onNodeWithText("Slate").performClick()
        themes = listOf("Ink", "Dune", "Slate")
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Done").performClick()
        compose.waitForIdle()
        assertEquals(listOf("Slate"), saved)
    }
}
