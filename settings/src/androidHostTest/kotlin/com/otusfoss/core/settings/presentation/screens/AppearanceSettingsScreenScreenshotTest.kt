package com.otusfoss.core.settings.presentation.screens

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.mail.brand.elements.MailAppIcon
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_calendar_month
import com.otusfoss.core.settings.presentation.AnimationSettingsState
import com.otusfoss.core.settings.presentation.AppIconSettingsState
import com.otusfoss.core.settings.presentation.DateFormatSettingsState
import com.otusfoss.core.settings.presentation.FontSettingsState
import com.otusfoss.core.settings.presentation.ThemeSettingsState
import com.otusfoss.core.settings.presentation.components.ChoiceRowSpec
import com.otusfoss.core.settings.presentation.components.SettingsSectionSpec
import com.otusfoss.core.settings.presentation.components.ToggleRowSpec
import com.otusfoss.core.settings.presentation.components.appIconRow
import com.otusfoss.core.settings.presentation.components.appearanceSections
import com.otusfoss.core.settings.screenshot.screenScreenshot
import com.otusfoss.core.storage.inMemoryChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/**
 * The shared Appearance page with an app's own rows, and the sheets its rows open. The date format
 * row shows today's date, so the page shows a fixed row in its place.
 */
@RunWith(RobolectricTestRunner::class)
class AppearanceSettingsScreenScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun page() = shot("appearance_settings")

    @Test
    fun fontSheet() = shot("appearance_settings_font_sheet") { onNodeWithText("Font").performClick() }

    @Test
    fun animationSheet() = shot("appearance_settings_animation_sheet") { onNodeWithText("Animations").performClick() }

    @Test
    fun appIconSheet() = shot("appearance_settings_app_icon_sheet") { onNodeWithText("App icon").performClick() }

    private fun shot(
        name: String,
        act: ComposeContentTestRule.() -> Unit = {},
    ) {
        val look =
            listOf(
                appIconRow(AppIconSettingsState(inMemoryChoice())) { MailAppIcon(it) },
                ToggleRowSpec("Show avatars", checked = true, {}),
            )
        val sections =
            appearanceSections(
                DateFormatSettingsState(inMemoryChoice()),
                ThemeSettingsState(inMemoryChoice()),
                AnimationSettingsState(inMemoryChoice()),
                FontSettingsState(inMemoryChoice()),
                openTheme = {},
                look = look,
            ).map { section ->
                SettingsSectionSpec(
                    section.title,
                    section.rows.map {
                        if (it.title ==
                            DATE
                        ) {
                            dateRow
                        } else {
                            it
                        }
                    },
                )
            }
        compose.screenScreenshot(name, act) { AppearanceSettingsScreen(sections, onBack = {}) }
    }

    private val dateRow =
        ChoiceRowSpec(
            DATE,
            "Device",
            {},
            icon = Res.drawable.symbol_calendar_month,
            description = "Shown as Mar 12, 2026",
        )

    private companion object {
        const val DATE = "Date format"
    }
}
