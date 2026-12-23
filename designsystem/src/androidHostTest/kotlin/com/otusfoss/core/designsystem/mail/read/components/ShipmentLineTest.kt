package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_content_copy
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertFalse

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ShipmentLineTest {
    @get:Rule val compose = createComposeRule()

    private val status = "Out for delivery"
    private val arrival = "Thu 10 Dec, 14:00 to 16:00"
    private val number = "12345.0012345678"
    private val copy = UiAction("Copy tracking number", Res.drawable.symbol_content_copy) {}
    private val track = UiAction("Open tracking") {}

    @Test
    fun aParcelIsOneLineUntilItIsTapped() {
        var open by mutableStateOf(false)
        compose.screenshot("shipment_line") { Parcel(number, open) { open = !open } }
        compose.onNodeWithText(number).assertDoesNotExist()
        compose.onNodeWithText(status).performClick()
        compose.onNodeWithText(number, useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithText(track.label).assertHeightIsAtLeast(Sizes.touchTarget)
    }

    @Test
    @Config(qualifiers = "w412dp-h892dp-xxhdpi")
    fun opened() = compose.screenshot("shipment_line_open") { Parcel(number, open = true) {} }

    @Test
    fun openedLight() =
        compose.screenshot("shipment_line_open_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            Parcel(number, open = true) {}
        }

    @Test
    @Config(qualifiers = "w320dp-h800dp-mdpi")
    fun largeTextKeepsTheFullNumberAndButtonLabel() {
        val longNumber = "123456789012345678901234567890"
        compose.screenshot("shipment_line_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                Parcel(longNumber, open = true) {}
            }
        }
        listOf(longNumber, track.label).forEach { label ->
            val node = compose.onNodeWithText(label, useUnmergedTree = true).assertIsDisplayed()
            val results =
                buildList<TextLayoutResult> {
                    node.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(this) }
                }
            assertFalse(results.single().didOverflowHeight, label)
        }
    }

    @Composable
    private fun Parcel(
        id: String,
        open: Boolean,
        onToggle: () -> Unit,
    ) = ContextLines { ShipmentLine(status, id, copy, track, open, onToggle, estimate = arrival) }
}
