package com.otusfoss.core.designsystem.calendar.schedule.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.shared.settings.components.ThemePhonePreview
import com.otusfoss.core.designsystem.shared.settings.components.rememberPhoneExpansion
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** Calendar's Schedule on the phone of a theme preview, which is drawn in the app's own theme. */
@RunWith(RobolectricTestRunner::class)
class SchedulePhoneScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun shrunk() = shot("schedule_phone", OtusPalette.Otus)

    @Test
    fun light() = shot("schedule_phone_light", ThemeChoice(ThemeBase.Light).palette)

    @Test
    fun grown() =
        shot("schedule_phone_grown", OtusPalette.Otus) {
            onNodeWithContentDescription("Preview of the app in this theme").performClick()
        }

    @Test
    fun aScreenReaderHearsNoneOfItsParts() {
        shot("schedule_phone", OtusPalette.Otus)
        listOf("Coffee with Eli", "New event", "Agenda").forEach {
            compose.onNodeWithText(it).assertDoesNotExist()
        }
    }

    private fun shot(
        name: String,
        palette: OtusPalette,
        act: ComposeContentTestRule.() -> Unit = {},
    ) = compose.screenshot(name, act, palette) {
        WithBackDispatcher {
            val expansion = rememberPhoneExpansion()
            ThemePhonePreview(palette, expansion, Modifier.fillMaxWidth()) { SchedulePhoneScreen(expansion) }
        }
    }
}
