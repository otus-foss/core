package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.mail.inbox.components.InboxPhonePanel
import com.otusfoss.core.designsystem.mail.inbox.components.InboxPhoneScreen
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ThemePhonePreviewScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun shrunk() = compose.screenshot("theme_phone_preview") { Phone(ThemeChoice(ThemeBase.Light).palette) }

    // The preview draws its own palette, so a light theme previews on the dark app the same way.
    @Test
    fun shrunkOnLightApp() =
        compose.screenshot("theme_phone_preview_light_app", palette = ThemeChoice(ThemeBase.Light).palette) {
            Phone(OtusPalette.Otus)
        }

    @Test
    fun grown() =
        compose.screenshot("theme_phone_preview_grown", { grow() }) { Phone(ThemeChoice(ThemeBase.Light).palette) }

    @Composable
    private fun Phone(palette: OtusPalette) =
        WithBackDispatcher {
            val expansion = rememberPhoneExpansion()
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxWidth()) {
                    Box(Modifier.fillMaxWidth().height(PANEL))
                    ThemePhonePreview(palette, expansion) { InboxPhoneScreen(palette, expansion) }
                }
                ThemePhonePanel(palette, expansion, Modifier.fillMaxWidth().height(PANEL)) { InboxPhonePanel(palette) }
            }
        }

    private fun ComposeContentTestRule.grow() {
        onNodeWithContentDescription("Preview of the app in this theme").performClick()
    }

    private companion object {
        val PANEL = 96.dp
    }
}
