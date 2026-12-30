package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ToggleSwitchButtonTest {
    @get:Rule
    val compose = createComposeRule()

    private var checked by mutableStateOf(false)

    @Test
    fun aTapTurnsItOnUnderATouchTargetOfItsOwn() {
        compose.setContent { OtusTheme { ToggleSwitchButton(checked, { checked = it }, "Show Work") } }
        val switch = compose.onNodeWithContentDescription("Show Work")
        switch.assertIsOff().assertWidthIsAtLeast(Sizes.touchTarget).assertHeightIsAtLeast(Sizes.touchTarget)

        switch.performClick()

        switch.assertIsOn()
    }
}
