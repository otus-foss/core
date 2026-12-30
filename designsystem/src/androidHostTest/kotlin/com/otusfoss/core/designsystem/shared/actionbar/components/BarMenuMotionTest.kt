package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.MenuMotionTest
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The menu of the bar's main button, which a tap on the button opens and a picked row closes. */
@RunWith(RobolectricTestRunner::class)
class BarMenuMotionTest : MenuMotionTest(corner = TransformOrigin(1f, 1f)) {
    private val menu = BarMenu()
    private val actions = listOf(UiAction("Contact") {}, UiAction("Label") { picks++ })

    @Composable
    override fun Menu() =
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomEnd) {
            Box(Modifier.size(ActionBarTokens.height)) { menu.Menu(actions, end = true) }
        }

    override fun turn(opens: Boolean) {
        if (opens) compose.runOnIdle(menu.click(actions)) else tapRow()
    }
}
