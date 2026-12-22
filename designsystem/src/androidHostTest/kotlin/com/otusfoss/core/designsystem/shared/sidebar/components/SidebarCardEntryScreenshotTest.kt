package com.otusfoss.core.designsystem.shared.sidebar.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_inbox
import com.otusfoss.core.designsystem.resources.symbol_mail
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.rows.components.RowDensity
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SidebarCardEntryScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectedAndNot() = compose.screenshot("sidebar_card_entry") { Entries() }

    @Test
    fun selectedAndNotLight() =
        compose.screenshot("sidebar_card_entry_light", palette = ThemeChoice(ThemeBase.Light).palette) { Entries() }

    @Test
    fun tallCardWithBadgeAndALongLabel() =
        compose.screenshot("sidebar_card_entry_tall") {
            Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Invitations("Invitations", selected = false)
                Invitations("Invitations", selected = true)
                Invitations("Invitations from the whole studio and everyone at home", selected = false)
            }
        }

    @Composable
    private fun Entries() =
        Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SidebarCardEntry("Inbox", Res.drawable.symbol_inbox, selected = true, {}, count = "42")
            SidebarCardEntry("Inbox", Res.drawable.symbol_inbox, selected = false, {})
        }

    @Composable
    private fun Invitations(
        label: String,
        selected: Boolean,
    ) = SidebarCardEntry(
        label,
        Res.drawable.symbol_mail,
        selected,
        {},
        badge = "1",
        density = RowDensity.Regular,
    )
}
