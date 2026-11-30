package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class AccountGroupRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun states() =
        compose.screenshot("account_group_row") {
            Column(Modifier.width(340.dp)) {
                AccountGroupRow("Work", DemoPeople.ada, expanded = true, {}) {
                    IconButton("New folder", {}, look = IconButtonLook.Bare) { Symbol(Res.drawable.symbol_add) }
                }
                AccountGroupRow("Home", DemoPeople.grace, expanded = false, {})
                AccountGroupRow(
                    "margaret.hamilton@analytical-engine.example.com",
                    DemoPeople.margaret,
                    expanded = false,
                    {},
                )
            }
        }
}
