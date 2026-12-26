package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class PresetMarksTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun marksShareOneRowWhileTheirWordsStayApart() = assertEquals(5, marksPerRow(WORDS, 330.dp))

    @Test
    fun marksTakeMoreRowsWhenTwoWordsWouldTouch() {
        assertEquals(3, marksPerRow(WORDS, 300.dp))
        assertEquals(2, marksPerRow(WORDS, 180.dp))
        assertEquals(1, marksPerRow(WORDS, 100.dp))
    }

    @Test
    fun largeText() =
        compose.screenshot("preset_card_large_text") {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                PresetCard(DemoPresets.private, selected = false, expanded = false, {}, {}, Modifier.width(328.dp)) {}
            }
        }

    private companion object {
        val WORDS = listOf(49.dp, 70.dp, 40.dp, 45.dp, 45.dp)
    }
}
