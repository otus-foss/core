package com.otusfoss.core.designsystem.shared.overlays.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ScrimScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun strengths() = compose.screenshot("scrim_strengths") { Strengths() }

    @Test
    fun strengthsLight() =
        compose.screenshot("scrim_strengths_light", palette = ThemeChoice(ThemeBase.Light).palette) { Strengths() }

    @Composable
    private fun Strengths() {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0f, HALF, 1f).forEach { Page(it) }
        }
    }

    @Composable
    private fun Page(visible: Float) {
        Box(Modifier.size(104.dp, 96.dp).background(OtusColors.bgLight), contentAlignment = Alignment.Center) {
            Text("Inbox")
            Scrim("Dismiss", visible, onClick = {})
        }
    }

    private companion object {
        const val HALF = 0.5f
    }
}
