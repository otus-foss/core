package com.otusfoss.core.designsystem.shared.panels.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class CollapsingTitleScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** Open, on its way, and closed to one line that fades where it is cut. */
    @Test
    fun steps() =
        compose.screenshot("collapsing_title") {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                listOf(0f, 0.5f, 1f).forEach {
                    CollapsingTitle(
                        "Contract for the new studio, second draft with comments",
                        { it },
                        Modifier.width(280.dp),
                        maxLines = 2,
                    )
                }
            }
        }
}
