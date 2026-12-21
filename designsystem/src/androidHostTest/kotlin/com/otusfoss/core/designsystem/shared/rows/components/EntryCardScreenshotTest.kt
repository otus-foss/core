package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class EntryCardScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    private val people = listOf(DemoPeople.mira, DemoPeople.tomas, DemoPeople.lena, DemoPeople.sam)

    @Test
    fun sizes() =
        compose.screenshot("entry_card_sizes") {
            Page {
                Entry(DemoPeople.mira, EntrySize.Compact)
                Entry(DemoPeople.tomas, EntrySize.Comfortable)
            }
        }

    // The middle two are selected and joined: square inner corners, one block across the gap.
    @Test
    fun selectedRun() = compose.screenshot("entry_card_selected_run") { Run() }

    @Test
    fun selectedRunLight() =
        compose.screenshot("entry_card_selected_run_light", palette = ThemeChoice(ThemeBase.Light).palette) { Run() }

    @Composable
    private fun Run() =
        Page {
            val selected = setOf(1, 2)
            people.indices.forEach { index ->
                Entry(
                    people[index],
                    EntrySize.Compact,
                    rowSelection(people.indices.toList(), index, selected),
                    entryNeighbors(index, people.size),
                )
            }
        }

    @Composable
    private fun Page(content: @Composable () -> Unit) =
        Column(
            Modifier.width(344.dp).background(OtusColors.bgRegular).padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(EntryTokens.gap),
        ) { content() }

    @Composable
    private fun Entry(
        person: NamedAvatar,
        size: EntrySize,
        selection: RowSelection? = null,
        neighbors: EntryNeighbors = EntryNeighbors(),
    ) = EntryCard(
        EntryTaps({}),
        leading = { PersonAvatar(person.avatar, size.avatarSize) },
        selection = selection,
        neighbors = neighbors,
        size = size,
    ) {
        Column {
            Text(person.name)
            Text("Lunch on Friday?", color = OtusColors.text2)
        }
    }
}
