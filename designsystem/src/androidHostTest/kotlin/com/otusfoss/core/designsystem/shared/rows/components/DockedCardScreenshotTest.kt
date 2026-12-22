package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.OnPage
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.components.SegmentedToggle
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickRow
import com.otusfoss.core.designsystem.shared.selection.components.PickStyle
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.colors.ThemeBase
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.tokens.people.AvatarTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class DockedCardScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun barAtTheBottom() = picture("docked_card_bottom") { People(DockSide.Bottom, primary = true) }

    @Test
    fun barAtTheTop() = picture("docked_card_top") { People(DockSide.Top, primary = true) }

    @Test
    fun plain() = picture("docked_card_plain") { People(DockSide.Bottom, primary = false) }

    @Test
    fun light() =
        picture("docked_card_light", ThemeChoice(ThemeBase.Light).palette) {
            People(DockSide.Bottom, primary = true)
        }

    // The accent itself would leave the light text unreadable here.
    @Test
    fun yellowAccent() =
        picture("docked_card_yellow", ThemeChoice().withAccent(Color(0xFFF2C94C)).palette) {
            People(DockSide.Bottom, primary = true)
        }

    @Test
    fun barWithAnotherControl() =
        picture("docked_card_other_content") {
            DockedCard(
                bar = { SegmentedToggle(listOf("Day", "Week"), selected = 0, onSelect = {}) },
                side = DockSide.Top,
            ) { Text("Any content", Modifier.padding(16.dp)) }
        }

    @Test
    fun theWholeBarIsTheButton() {
        var clicks = 0
        compose.setContent { DockedCard(bar = { DockedCardButton("Connect", { clicks++ }) }) { Text("Ada") } }
        compose.onNodeWithText("Connect").performClick()
        assertEquals(1, clicks)
    }

    private fun picture(
        name: String,
        palette: OtusPalette = OtusPalette.Otus,
        content: @Composable () -> Unit,
    ) = compose.screenshot(name, palette = palette) { OnPage { content() } }

    @Composable
    private fun People(
        side: DockSide,
        primary: Boolean,
    ) {
        DockedCard(bar = { DockedCardButton("Connect 1 account", {}) }, side = side, primary = primary) {
            Person(NamedAvatar("Ada Lovelace", DemoPeople.ada), picked = true)
            Person(NamedAvatar("Grace Hopper", DemoPeople.grace), picked = false)
        }
    }

    @Composable
    private fun Person(
        person: NamedAvatar,
        picked: Boolean,
    ) {
        val mark = PickMark(picked, multiple = true, PickStyle.CheckCircle)
        PickRow(person.name, null, mark, {}) { PersonAvatar(person.avatar, AvatarTokens.menuSize) }
    }
}
