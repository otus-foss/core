package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class OnboardingHeroScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun welcome() = compose.screenshot("onboarding_hero") { Welcome() }

    @Test
    fun welcomeLight() =
        compose.screenshot("onboarding_hero_light", palette = ThemeChoice(ThemeBase.Light).palette) { Welcome() }

    @Test
    fun titleOnly() =
        compose.screenshot("onboarding_hero_title_only") {
            WithBackDispatcher {
                OnboardingFrame(4 to 4, onBack = {}) {
                    OnboardingHeroBody("You're all set", UiAction("Open Inbox", onClick = {}))
                }
            }
        }

    @Composable
    private fun Welcome() =
        WithBackDispatcher {
            OnboardingFrame(1 to 4, onBack = null) {
                OnboardingHeroBody(
                    "Welcome to Otus Mail",
                    UiAction("Get started", onClick = {}),
                    body = "Private, fast mail for your JMAP account.",
                    secondary = UiAction("Restore a backup", onClick = {}),
                    link = UiAction("Privacy policy", onClick = {}),
                )
            }
        }
}
