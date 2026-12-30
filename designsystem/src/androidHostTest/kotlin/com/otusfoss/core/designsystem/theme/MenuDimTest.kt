package com.otusfoss.core.designsystem.theme

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import com.otusfoss.core.designsystem.screenshot.windowBitmap
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.ContextMenu
import com.otusfoss.core.designsystem.shared.settings.components.ThemeCard
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** The app dims behind an open menu and brightens once it has closed. */
@RunWith(RobolectricTestRunner::class)
class MenuDimTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val light: OtusPalette = ThemeChoice(ThemeBase.Light).palette
    private var open by mutableStateOf(false)

    /** The page's color far from the menu. */
    private fun corner(): Int = compose.windowBitmap().run { getPixel(width - 1, height - 1) }

    @Test
    fun theAppDimsWhileAMenuIsOpen() {
        compose.setContent {
            OtusTheme(light) {
                Box(Modifier.fillMaxSize()) {
                    if (open) ContextMenu(listOf(UiAction("Archive") {}), Offset(20f, 20f)) { open = false }
                }
            }
        }
        val page = light.bgRegular.toArgb()
        assertEquals(page, corner())

        open = true
        assertNotEquals(page, corner())

        open = false
        assertEquals(page, corner())
    }

    @Test
    fun aThemeCardsMenuLeavesThePageUndimmed() {
        compose.setContent {
            OtusTheme(light) {
                Box(Modifier.fillMaxSize()) {
                    ThemeCard("Ink", light, selected = false, onClick = {}, actions = listOf(UiAction("Duplicate") {}))
                }
            }
        }
        compose.onNodeWithText("Ink").performTouchInput { longClick() }

        compose.onNodeWithText("Duplicate").assertExists()
        assertEquals(light.bgRegular.toArgb(), corner())
    }
}
