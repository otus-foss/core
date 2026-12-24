package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PersonPillScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun sizes() =
        compose.screenshot("person_pill_sizes") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PersonPill(DemoPeople.mira.name, DemoPeople.mira.avatar, PersonPillSize.Regular)
                PersonPill(DemoPeople.tomas.name, DemoPeople.tomas.avatar, PersonPillSize.Small)
                PersonPill(DemoPeople.lena.name, DemoPeople.lena.avatar, PersonPillSize.Regular, onClick = {})
            }
        }

    // The pill turns gray on a surface, where its avatar takes the page's color.
    @Test
    fun onASurface() =
        compose.screenshot("person_pill_surface") {
            CompositionLocalProvider(LocalOnSurface provides true) {
                PersonPill(DemoPeople.mira.name, DemoPeople.mira.avatar, PersonPillSize.Regular)
            }
        }

    // A quote's date after the divider, short with the toggle, in full once expanded, and without one.
    @Test
    fun withDate() =
        compose.screenshot("person_pill_date") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Small(PillDetail("12 Mar", onToggle = {}))
                Small(PillDetail("Thursday, 12 March 2026, 09:41", expanded = true, onToggle = {}))
                Small(PillDetail("Yesterday"))
            }
        }

    @Test
    fun longName() =
        compose.screenshot("person_pill_long_name") {
            PersonPill(
                "Margaret Hamilton-Lovelace of the Analytical Engine",
                DemoPeople.margaret,
                PersonPillSize.Regular,
                Modifier.widthIn(max = 240.dp),
            )
        }

    @Composable
    private fun Small(detail: PillDetail) =
        PersonPill(DemoPeople.tomas.name, DemoPeople.tomas.avatar, PersonPillSize.Small, detail = detail)
}
