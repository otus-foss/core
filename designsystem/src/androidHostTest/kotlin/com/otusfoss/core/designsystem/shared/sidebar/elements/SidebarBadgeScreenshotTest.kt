package com.otusfoss.core.designsystem.shared.sidebar.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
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
class SidebarBadgeScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // A one-digit count is round; a longer one stretches. The ring takes the color it sits on.
    @Test
    fun counts() =
        compose.screenshot("sidebar_badge") {
            Row(
                Modifier.background(OtusColors.bgLight).padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SidebarBadge("3", surface = OtusColors.bgLight)
                SidebarBadge("42", surface = OtusColors.bgLight)
                SidebarBadge("999+", surface = OtusColors.bgLight)
            }
        }
}
