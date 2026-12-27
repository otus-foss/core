package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalComposeUiApi::class)
class PanelExpansionKeysTest {
    @get:Rule
    val compose = createComposeRule()

    private var enabled by mutableStateOf(true)

    @Test
    fun altArrowsOpenIntoTheRoomAndGiveTheFocusBackToTheRowItLeft() {
        page()
        node("Row 3").requestFocus()
        alt("Row 3", Key.DirectionDown)
        node("In the room").assertIsFocused()
        alt("In the room", Key.DirectionUp)
        node("Row 3").assertIsFocused()
        node("In the room").assertDoesNotExist()
    }

    @Test
    fun escapeClosesAndGivesTheFocusBackToTheHeader() {
        page()
        node("Header").requestFocus()
        alt("Header", Key.DirectionDown)
        node("In the room").performKeyInput { pressKey(Key.Escape) }
        node("Header").assertIsFocused()
    }

    @Test
    fun nothingOpensWhileDisabled() {
        enabled = false
        page()
        node("Row 3").requestFocus()
        alt("Row 3", Key.DirectionDown)
        node("In the room").assertDoesNotExist()
    }

    private fun page() {
        compose.setContent {
            LocalInputModeManager.current.requestInputMode(InputMode.Keyboard)
            OtusTheme {
                val expansion = rememberPanelExpansion(listOf(160.dp))
                ExpansionKeys(expansion, Modifier.fillMaxSize(), enabled) {
                    LazyColumn {
                        items((1..5).toList(), key = { it }) { Target("Row $it", Modifier.expansionReturnPoint()) }
                    }
                    ContextPanel(motion = PanelMotion(expansion = expansion, expanded = { Target("In the room") })) {
                        Target("Header")
                    }
                }
            }
        }
    }

    private fun alt(
        on: String,
        key: Key,
    ) {
        node(on).performKeyInput { withKeyDown(Key.AltLeft) { pressKey(key) } }
    }

    private fun node(text: String): SemanticsNodeInteraction = compose.onNodeWithText(text)
}

@Composable
private fun Target(
    name: String,
    modifier: Modifier = Modifier,
) {
    Box(modifier.size(width = 200.dp, height = 48.dp).clickable {}) { Text(name) }
}
