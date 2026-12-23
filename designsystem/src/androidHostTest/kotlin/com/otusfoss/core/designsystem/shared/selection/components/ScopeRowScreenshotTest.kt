package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ScopeRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun tree() =
        compose.screenshot("scope_row") {
            Column(Modifier.width(340.dp)) {
                ScopeRow(
                    ScopeOption("Every account", listOf(DemoPeople.ada, DemoPeople.grace), count = "24"),
                    false,
                    {},
                )
                ScopeRow(
                    ScopeOption("Work", listOf(DemoPeople.ada), subtitle = "2 addresses", count = "12"),
                    chosen = true,
                    {},
                    expanded = true,
                )
                ScopeChildRow(ScopeOption("ada@example.com", listOf(DemoPeople.ada), count = "9"), false, {})
                ScopeChildRow(ScopeOption("billing@example.com", listOf(DemoPeople.ada), pinned = true), false, {})
                ScopeRow(
                    ScopeOption("Home", listOf(DemoPeople.grace), subtitle = "grace@example.org", pinned = true),
                    chosen = false,
                    {},
                    expanded = false,
                )
            }
        }
}
