package com.otusfoss.core.designsystem.shared.sidebar.elements

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_folder
import com.otusfoss.core.designsystem.resources.symbol_inbox
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SidebarDividerScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun betweenGroups() =
        compose.screenshot("sidebar_divider") {
            Column(Modifier.width(280.dp)) {
                SidebarEntry("Inbox", Res.drawable.symbol_inbox, selected = false, {})
                SidebarDivider()
                SidebarEntry("Receipts", Res.drawable.symbol_folder, selected = false, {})
            }
        }
}
