package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_group
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.shared.rows.components.RowSelection
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class ContactRowScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun sheetRows() =
        compose.screenshot("contact_rows") {
            Column(Modifier.width(320.dp)) {
                ContactRow("Mira Chen", "mira@example.org", DemoPeople.mira.avatar, {})
                ContactRow(
                    "Margaret Hamilton-Knuth",
                    "margaret.hamilton-knuth@analytical-engine.example.org",
                    DemoPeople.margaret,
                    {},
                )
            }
        }

    /** A run of three entries, with a detail and a book pill at their end. */
    @Test
    fun entries() =
        compose.screenshot("contact_entries") {
            Column(Modifier.width(344.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ContactEntry(
                    "Mira Chen",
                    "mira@example.org",
                    DemoPeople.mira.avatar,
                    EntryTaps({}),
                    end = ContactEntryEnd(detail = "+1"),
                )
                ContactEntry(
                    "Design team",
                    "6 people",
                    DemoPeople.lena.avatar,
                    EntryTaps({}),
                    end = ContactEntryEnd(label = ContactRowLabel("Team", Res.drawable.symbol_group)),
                )
                ContactEntry(
                    "Tomas Berg",
                    "tomas@example.org",
                    DemoPeople.tomas.avatar,
                    EntryTaps({}),
                )
            }
        }

    /** In a list to pick from, a check marks the people picked. */
    @Test
    fun picking() =
        compose.screenshot("contact_rows_picking") {
            Column(Modifier.width(344.dp)) {
                ContactRow("Mira Chen", "mira@example.org", DemoPeople.mira.avatar, {}, picked = true)
                ContactRow("Tomas Berg", "tomas@example.org", DemoPeople.tomas.avatar, {}, picked = false)
            }
        }

    /** Selecting: the selected entry fills with a check in place of its avatar. */
    @Test
    fun selecting() =
        compose.screenshot("contact_entries_selecting") {
            Column(Modifier.width(344.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                ContactEntry(
                    "Mira Chen",
                    "mira@example.org",
                    DemoPeople.mira.avatar,
                    EntryTaps({}),
                    selection = RowSelection(selected = true),
                )
                ContactEntry(
                    "Tomas Berg",
                    "tomas@example.org",
                    DemoPeople.tomas.avatar,
                    EntryTaps({}),
                    selection = RowSelection(selected = false),
                )
            }
        }
}
