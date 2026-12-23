package com.otusfoss.core.designsystem.mail.compose.elements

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
class QuoteChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun shortAndLong() =
        compose.screenshot("quote_chip") {
            Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                QuoteChip("Grace Hopper wrote on 11 Oct", {})
                QuoteChip("Margaret Hamilton-Knuth wrote on Wednesday, 11 October 2026 at 17:50", {})
            }
        }
}
