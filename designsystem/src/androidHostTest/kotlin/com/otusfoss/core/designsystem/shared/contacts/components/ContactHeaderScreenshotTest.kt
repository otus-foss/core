package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ContactHeaderScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun viewing() =
        compose.screenshot("contact_header") {
            ContactHeader(DemoPeople.grace, listOf("Rear Admiral", "US Navy"), Modifier.width(320.dp))
        }

    /** In the editor, the avatar wears a pen badge. */
    @Test
    fun editing() =
        compose.screenshot("contact_header_editable") {
            ContactHeader(DemoPeople.grace, emptyList(), Modifier.width(320.dp), onEdit = {})
        }
}
