package com.otusfoss.core.designsystem.shared.onboarding.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class OnboardingFrameScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun withBack() =
        compose.screenshot("onboarding_frame") {
            WithBackDispatcher {
                OnboardingFrame(2 to 4, onBack = {}) {
                    OnboardingStepBody(
                        "Pick a starting point",
                        footer = { ActionButton("Continue", {}, Modifier.fillMaxWidth(), primary = true) },
                    ) { Text("Every setting can be changed later.") }
                }
            }
        }

    // Without a back action the chevron's slot stays empty, so the progress does not move.
    @Test
    fun firstStep() =
        compose.screenshot("onboarding_frame_first_step") {
            WithBackDispatcher {
                OnboardingFrame(1 to 4, onBack = null) {
                    OnboardingStepBody(
                        "Add your account",
                        footer = { ActionButton("Next", {}, Modifier.fillMaxWidth(), primary = true) },
                    ) {}
                }
            }
        }

    @Test
    fun stepProgress() =
        compose.screenshot("step_progress") {
            Column(Modifier.width(320.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                StepProgress(step = 1, steps = 3)
                StepProgress(step = 2, steps = 5)
                StepProgress(step = 12, steps = 12)
            }
        }
}
