package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.material.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w320dp-h640dp-mdpi")
class SheetHeaderRoomTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aLongTitleStaysClearOfAWordedActionAtALargeTextSize() {
        compose.setContent {
            OtusTheme {
                CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                    val save = UiAction("Save", onClick = {})
                    SheetFrame("Add to calendar", onDismiss = {}, done = save, doneIcon = null) { Text("Body") }
                }
            }
        }

        val title = compose.onNodeWithText("Add to calendar").getBoundsInRoot()
        val save = compose.onNodeWithText("Save").getBoundsInRoot()

        assertTrue(title.right <= save.left, "The title at $title runs into Save at $save")
    }
}
