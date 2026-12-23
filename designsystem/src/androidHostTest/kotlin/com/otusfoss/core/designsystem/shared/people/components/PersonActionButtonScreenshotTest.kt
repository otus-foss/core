package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PersonActionButtonScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val ada = NamedAvatar("Ada Lovelace", DemoPeople.ada)
    private val long = NamedAvatar("ada.lovelace.the.countess@analytical-engines.example.org", DemoPeople.ada)

    // The accent, the plain look, one that waits, and a name too long for the button.
    @Test
    fun looks() =
        compose.screenshot("person_action_button_looks") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PersonActionButton("Continue as", ada, {}, Modifier.fillMaxWidth(), primary = true)
                PersonActionButton("Continue as", ada, {}, Modifier.fillMaxWidth())
                PersonActionButton("Continue as", ada, {}, Modifier.fillMaxWidth(), primary = true, enabled = false)
                PersonActionButton("Continue as", long, {}, Modifier.fillMaxWidth())
            }
        }
}
