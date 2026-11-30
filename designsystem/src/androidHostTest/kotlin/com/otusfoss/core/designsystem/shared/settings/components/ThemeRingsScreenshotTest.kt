package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ThemeRingsScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // Every base's colors, each ring cut out of the card's color.
    @Test
    fun bases() =
        compose.screenshot("theme_rings") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeBase.entries.forEach { base ->
                    Box(Modifier.width(160.dp)) { ThemeRings(ThemeChoice(base = base).palette) }
                }
            }
        }
}
