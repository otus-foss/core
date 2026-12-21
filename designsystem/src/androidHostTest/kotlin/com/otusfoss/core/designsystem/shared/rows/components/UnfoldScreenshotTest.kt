package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class UnfoldScreenshotTest {
    @get:Rule
    val compose = createComposeRule()
    private lateinit var unfold: Unfold

    @Test
    fun open() = compose.screenshot("unfolding_strip_card_open") { Card(open = true) }

    // Early in a drag the open form shows its bottom part while the strip blurs away under it.
    @Test
    fun dragging() =
        compose.screenshot("unfolding_strip_card_dragging", { runOnIdle { unfold.dragBy(-EARLY_DRAG) } }) {
            Card(open = false)
        }

    @Composable
    private fun Card(open: Boolean) {
        unfold = rememberUnfold(open)
        UnfoldingStripCard(
            unfold,
            folded = 48.dp,
            foldedContent = { StripCard { Line("3 attachments") } },
            modifier = Modifier.width(320.dp),
        ) {
            Column {
                Line("Invoice 2026-031.pdf")
                Line("Receipt March.pdf")
                Line("Photo of the whiteboard.jpg")
            }
        }
    }

    @Composable
    private fun Line(text: String) = Text(text, Modifier.padding(16.dp, 12.dp), color = OtusColors.text1)

    private companion object {
        const val EARLY_DRAG = 24f
    }
}
