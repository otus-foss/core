package com.otusfoss.core.designsystem.shared.input.components

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.performTextInput
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class AmountFieldTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun digitsOfOtherScriptsArriveAsNumbersThatParse() {
        var amount = ""
        compose.setContent {
            OtusTheme { AmountField("Size", amount, { amount = it }, "KB", listOf("KB"), { it }, {}) }
        }
        compose.onNode(hasSetTextAction()).performTextInput("\u0665\u0660\u0660\u066B\u0665")
        compose.runOnIdle { assertEquals("500.5", amount) }
    }
}
