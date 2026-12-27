package com.otusfoss.core.designsystem.mail.quickview.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_attach_file
import com.otusfoss.core.designsystem.resources.symbol_event
import com.otusfoss.core.designsystem.resources.symbol_flag
import com.otusfoss.core.designsystem.resources.symbol_mail
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class QuickModulesScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    /** Four counts, the last empty, which dims. */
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

    /** Long counts at twice the text size, on a 320 dp screen, keep every digit. */
    @Test
    fun largeText() =
        compose.screenshot("quick_counts_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                QuickCounts(
                    listOf(
                        QuickCount("Unread", Res.drawable.symbol_mail, 1888) {},
                        QuickCount("Flagged", Res.drawable.symbol_flag, 888) {},
                        QuickCount("Files", Res.drawable.symbol_attach_file, 88) {},
                        QuickCount("Invites", Res.drawable.symbol_event, 0) {},
                    ),
                    Modifier.width(296.dp),
                )
            }
        }
}
