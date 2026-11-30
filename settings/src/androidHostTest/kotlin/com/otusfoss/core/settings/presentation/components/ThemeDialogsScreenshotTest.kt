package com.otusfoss.core.settings.presentation.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.settings.presentation.DemoSettings
import com.otusfoss.core.settings.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** The sheet that renames a custom theme and the popup that deletes it. */
@RunWith(RobolectricTestRunner::class)
class ThemeDialogsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val choice = DemoSettings.custom
    private val theme = requireNotNull(choice.customTheme)

    @Test
    fun rename() =
        compose.screenScreenshot("theme_dialog_rename") {
            ThemeDialogs(ThemeDialog.Rename(theme), choice, {}, {})
        }

    @Test
    fun delete() =
        compose.screenScreenshot("theme_dialog_delete") {
            ThemeDialogs(ThemeDialog.Delete(theme), choice, {}, {})
        }
}
