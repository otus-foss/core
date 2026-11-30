package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenScreenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ConfirmationScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun pendingQuestion() =
        compose.screenScreenshot("confirmation_dialog") {
            val confirmation = rememberConfirmation()
            LaunchedEffect(confirmation) {
                confirmation.run(ConfirmQuestion("Delete forever?", "3 messages can't be restored.", "Delete")) {}
            }
            confirmation.Dialog()
        }
}
