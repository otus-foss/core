package com.otusfoss.core.designsystem.shared.pages.elements

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PageSurfaceScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // The page on top hides the one behind it, whose text must not show through.
    @Test
    fun hidesPageBehind() =
        compose.screenshot("page_surface") {
            Box(Modifier.size(240.dp, 120.dp)) {
                Text("Inbox behind")
                Box(
                    Modifier.padding(start = 40.dp, top = 8.dp),
                ) { PageSurface { Text("Draft", Modifier.padding(16.dp)) } }
            }
        }
}
