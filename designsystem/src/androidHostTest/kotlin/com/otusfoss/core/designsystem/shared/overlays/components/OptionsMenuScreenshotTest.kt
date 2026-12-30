package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_drive_file_move
import com.otusfoss.core.designsystem.resources.symbol_label
import com.otusfoss.core.designsystem.resources.symbol_more_horiz
import com.otusfoss.core.designsystem.resources.symbol_notifications
import com.otusfoss.core.designsystem.resources.symbol_person
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class OptionsMenuScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val items =
        listOf(
            OptionsItem.Caption("Tomas Berg"),
            OptionsItem.Action(UiAction("Contact", Res.drawable.symbol_person) {}, opens = true),
            OptionsItem.Action(
                UiAction("Move", Res.drawable.symbol_drive_file_move) {},
                detail = "Usually Invoices",
                current = true,
            ),
            OptionsItem.Space,
            OptionsItem.Action(UiAction("Label", Res.drawable.symbol_label) {}),
            OptionsItem.Toggle("Notify", Res.drawable.symbol_notifications, checked = true) {},
        )

    @Test
    fun underButton() = compose.screenScreenshot("options_menu") { Menu(items) }

    @Test
    @Config(qualifiers = "w360dp-h360dp-xhdpi")
    fun scrolledInAShortWindow() =
        compose.screenScreenshot(
            "options_menu_scrolled",
            act = { onNodeWithText("Label 8").performScrollTo() },
        ) { Menu(List(12) { OptionsItem.Action(UiAction("Label $it", Res.drawable.symbol_label) {}) }) }

    @Composable
    private fun Menu(items: List<OptionsItem>) {
        Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.TopEnd) {
            Box {
                IconButton("More", {}) { Symbol(Res.drawable.symbol_more_horiz) }
                OptionsMenu(items, open = true, onDismiss = {})
            }
        }
    }
}
