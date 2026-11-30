package com.otusfoss.core.designsystem.shared.selection.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
class PickerChipScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    // Its own width, then given a width, which puts the chevron at the end.
    @Test
    fun chips() =
        compose.screenshot("picker_chip") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PickerChip(listOf(DemoPeople.ada), "ada@example.com", {})
                PickerChip(listOf(DemoPeople.ada, DemoPeople.grace), "All accounts", {}, Modifier.width(300.dp))
            }
        }
}
