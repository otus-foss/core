package com.otusfoss.core.designsystem.mail.sidebar.elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_inbox
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SidebarInboxEntryScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectedAndNot() = compose.screenshot("sidebar_inbox_entry") { Entries() }

    @Test
    fun selectedAndNotLight() =
        compose.screenshot("sidebar_inbox_entry_light", palette = ThemeChoice(ThemeBase.Light).palette) { Entries() }

    @Composable
    private fun Entries() =
        Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SidebarInboxEntry("Inbox", Res.drawable.symbol_inbox, selected = true, {}, count = "42")
            SidebarInboxEntry("Inbox", Res.drawable.symbol_inbox, selected = false, {})
        }
}
