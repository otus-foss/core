package com.otusfoss.core.designsystem.mail.quickview.components

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.resources.symbol_filter_list
import com.otusfoss.core.designsystem.resources.symbol_flag
import com.otusfoss.core.designsystem.resources.symbol_mail
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.Chip
import com.otusfoss.core.designsystem.shared.controls.elements.IconPill
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class QuickModulesScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** Four counts, the last empty, which hides its badge and dims. */
    @Test
    fun counts() =
        compose.screenshot("quick_counts") {
            QuickCounts(
                listOf(
                    QuickCount("Unread", Res.drawable.symbol_mail, 12) {},
                    QuickCount("Flagged", Res.drawable.symbol_flag, 3) {},
                    QuickCount("Files", Res.drawable.symbol_attach_file, 128) {},
                    QuickCount("Invites", Res.drawable.symbol_event, 0) {},
                ),
                Modifier.width(344.dp),
            )
        }

    /** More destinations than fit, fading before the trailing button. */
    @Test
    fun jump() =
        compose.screenshot("quick_jump") {
            QuickJump(
                trailing = { IconPill("All filters", Res.drawable.symbol_filter_list, selected = false, {}) },
                Modifier.width(344.dp),
            ) {
                listOf("Invoices", "Freelancing", "Clients", "Travel", "Receipts").forEach { Chip(it, {}) }
            }
        }
}
