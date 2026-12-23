package com.otusfoss.core.settings.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_upload
import com.otusfoss.core.designsystem.shared.rows.components.RowDensity
import com.otusfoss.core.settings.presentation.DemoSettings
import com.otusfoss.core.settings.screenshot.screenScreenshot
import com.otusfoss.core.settings.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** Settings rows declared as specs: each kind, a row that waits on another, and a choice's sheet. */
@RunWith(RobolectricTestRunner::class)
class SettingSectionsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun sections() = compose.screenshot("setting_sections") { Column { SettingSections(DemoSettings.sections) } }

    @Test
    fun compactRows() =
        compose.screenshot("setting_spec_rows_compact") {
            Column {
                DemoSettings.sections.flatMap { it.rows }.forEach {
                    SettingSpecRow(
                        it,
                        density = RowDensity.Compact,
                    )
                }
            }
        }

    @Test
    fun actionRow() =
        compose.screenshot("setting_action_row") {
            SettingSpecRow(
                ActionRowSpec("Export settings", {}, "Saves a file", Res.drawable.symbol_upload),
            )
        }

    @Test
    fun choiceOpensItsSheet() =
        compose.screenScreenshot(
            "setting_sections_choice_sheet",
            act = { onNodeWithText("Swipe left").performClick() },
        ) {
            Column { SettingSections(DemoSettings.sections) }
        }
}
