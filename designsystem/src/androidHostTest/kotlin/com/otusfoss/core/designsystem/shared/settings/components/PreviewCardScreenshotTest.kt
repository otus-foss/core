package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_delete
import com.otusfoss.core.designsystem.resources.symbol_edit
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.actionbar.components.ActionBar
import com.otusfoss.core.designsystem.shared.actionbar.components.BarAction
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PreviewCardScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun dark() = shot("preview_card")

    @Test
    fun light() = shot("preview_card_light", ThemeChoice(ThemeBase.Light).palette)

    @Test
    fun black() = shot("preview_card_black", ThemeChoice(ThemeBase.Black).palette)

    private fun shot(
        name: String,
        palette: OtusPalette = OtusPalette.Otus,
    ) = compose.screenshot(name, palette = palette) {
        OnPage {
            PreviewCard("Message list", "Inbox and folders", onClick = {}) {
                ActionBar(
                    BarAction(UiAction("New mail", Res.drawable.symbol_edit) {}),
                    secondary = listOf(BarAction(UiAction("Delete", Res.drawable.symbol_delete) {})),
                    onSurface = true,
                )
            }
        }
    }
}
