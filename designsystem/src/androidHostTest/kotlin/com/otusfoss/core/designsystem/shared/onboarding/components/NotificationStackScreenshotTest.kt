package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_mail
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class NotificationStackScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun dark() = compose.screenshot("notification_stack") { Example() }

    @Test
    fun light() =
        compose.screenshot("notification_stack_light", palette = ThemeChoice(ThemeBase.Light).palette) { Example() }

    // Long text wraps, and the cards behind grow with the front one.
    @Test
    fun wrappingText() =
        compose.screenshot("notification_stack_wrapping") {
            Example("Your parcel from the camera shop arrives tomorrow between nine and noon")
        }

    @Composable
    private fun Example(text: String = "Welcome to Otus Mail!") =
        NotificationStack(Res.drawable.symbol_mail, "Otus", text)
}
