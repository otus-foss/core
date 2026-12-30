package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.calendar.brand.elements.CalendarAppIcon
import com.otusfoss.core.designsystem.mail.brand.elements.MailAppIcon
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.brand.AppIconStyle
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens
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
        compose.screenshot("notification_stack_light", palette = ThemeChoice(ThemeBase.Light).palette) {
            Example { CalendarAppIcon(size = OnboardingTokens.stackIcon) }
        }

    // One long text wraps, and every card grows with it.
    @Test
    fun wrappingText() =
        compose.screenshot("notification_stack_wrapping") {
            Example("Your parcel from the camera shop arrives tomorrow between nine and noon")
        }

    @Composable
    private fun Example(
        text: String = "Welcome to Otus Mail!",
        icon: @Composable () -> Unit = { MailAppIcon(AppIconStyle.Accent, size = OnboardingTokens.stackIcon) },
    ) = Box(Modifier.background(OtusColors.bgRegular)) {
        NotificationStack(
            listOf(
                ExampleNotification("Otus", text),
                ExampleNotification("Tim", "Coffee on Thursday?"),
                ExampleNotification("Ada", "Photos from the weekend"),
                ExampleNotification("Grace", "Slides for Monday"),
            ),
            icon = icon,
        )
    }
}
