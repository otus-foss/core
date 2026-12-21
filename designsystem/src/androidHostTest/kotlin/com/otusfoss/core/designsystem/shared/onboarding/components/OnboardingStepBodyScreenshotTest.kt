package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.controls.elements.TextLink
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class OnboardingStepBodyScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // Content taller than the room scrolls under the footer, which stays at the bottom.
    @Test
    fun overflowingContent() =
        compose.screenshot("onboarding_step_body_overflow") {
            WithBackDispatcher {
                OnboardingFrame(3 to 4, onBack = {}) {
                    OnboardingStepBody(
                        "How should Otus start?",
                        footer = {
                            ActionButton("Continue", {}, Modifier.fillMaxWidth(), primary = true)
                            TextLink("Skip for now", {})
                        },
                    ) {
                        PresetCard(DemoPresets.private, selected = true, expanded = false, {}, {}) {}
                        PresetCard(DemoPresets.relaxed, selected = false, expanded = false, {}, {}) {}
                        PresetCard(DemoPresets.private, selected = false, expanded = false, {}, {}) {}
                    }
                }
            }
        }
}
