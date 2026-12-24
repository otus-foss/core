package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_label
import com.otusfoss.core.designsystem.resources.symbol_more_horiz
import com.otusfoss.core.designsystem.resources.symbol_person
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OptionsMenuMotionTest : MenuMotionTest(corner = TransformOrigin(1f, 0f)) {
    private var open by mutableStateOf(false)

    @Composable
    override fun Menu() =
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
            Box {
                IconButton("More", {}) { Symbol(Res.drawable.symbol_more_horiz) }
                OptionsMenu(items, open) { open = false }
            }
        }

    override fun turn(opens: Boolean) = compose.runOnIdle { open = opens }

    private val items =
        listOf(
            OptionsItem.Action(UiAction("Contact", Res.drawable.symbol_person) {}),
            OptionsItem.Action(UiAction("Label", Res.drawable.symbol_label) { picks++ }),
        )
}
