package com.otusfoss.core.designsystem.shared.swipe.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_archive
import com.otusfoss.core.designsystem.resources.symbol_delete
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SwipeBackdropScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val archive = SwipeAction(UiAction("Archive", Res.drawable.symbol_archive) {})
    private val delete = SwipeAction(UiAction("Delete", Res.drawable.symbol_delete) {}, dismisses = true)
    private val band = Modifier.width(340.dp).height(64.dp)
    private val inset = PaddingValues(horizontal = 16.dp)

    // Before the threshold with a small icon, past it with the word, and flashing on a committed release.
    @Test
    fun stages() =
        compose.screenshot("swipe_backdrop") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SwipeBackdrop(archive, armed = false, fromStart = true, flash = 0f, inset, band)
                SwipeBackdrop(delete, armed = true, fromStart = false, flash = 0f, inset, band)
                SwipeBackdrop(delete, armed = true, fromStart = false, flash = FLASH, inset, band)
            }
        }

    private companion object {
        const val FLASH = 0.3f
    }
}
