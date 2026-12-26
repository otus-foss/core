package com.otusfoss.core.designsystem.mail.compose.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_delete
import com.otusfoss.core.designsystem.resources.symbol_edit
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.OptionsItem
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ImageBarScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun presetChosen() = compose.screenshot("image_bar_preset") { OnPage { Bar(width = 132.dp) } }

    @Test
    fun freeWidth() = compose.screenshot("image_bar_free_width") { OnPage { Bar(width = 150.dp) } }

    @Test
    fun optionsOpen() =
        compose.screenScreenshot("image_bar_options", act = {
            onNodeWithContentDescription("Image options").performClick()
        }) {
            Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.BottomCenter) { Bar(width = 132.dp) }
        }

    @Composable
    private fun Bar(width: Dp) =
        WithBackDispatcher {
            ImageBar(
                ImageSizing(width, PRESETS, onWidthChange = {}),
                listOf(
                    OptionsItem.Action(UiAction("Replace image", Res.drawable.symbol_edit) {}),
                    OptionsItem.Action(UiAction("Remove image", Res.drawable.symbol_delete) {}),
                ),
                onDone = {},
            )
        }

    private companion object {
        val PRESETS = listOf(ImagePreset("Small", 88.dp), ImagePreset("Medium", 132.dp), ImagePreset("Large", 200.dp))
    }
}
