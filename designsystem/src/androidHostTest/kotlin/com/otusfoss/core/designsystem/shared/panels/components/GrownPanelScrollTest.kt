package com.otusfoss.core.designsystem.shared.panels.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** A grown panel whose last stop holds more than fits still reaches its end. */
@RunWith(RobolectricTestRunner::class)
class GrownPanelScrollTest {
    @get:Rule
    val compose = createComposeRule()
    private lateinit var expansion: PanelExpansion

    @Composable
    private fun Line(
        text: String,
        height: Dp,
    ) = Box(Modifier.fillMaxWidth().height(height), Alignment.BottomStart) { Text(text) }

    @Test
    fun theLastStopScrollsToItsEndAndTheQuickViewStartsAtTheTopAgain() {
        compose.setContent {
            expansion = rememberPanelExpansion(listOf(150.dp, 300.dp))
            Box(Modifier.height(300.dp)) {
                GrownPanelLayers(
                    expansion,
                    lastStopOpen = rememberLastStopShows(expansion),
                    quick = { Line("Move to", 50.dp) },
                    lastStop = { Line("Show original", 900.dp) },
                    shared = { Line("From Grace", 40.dp) },
                )
            }
        }
        compose.runOnIdle { expansion.expandTo(GROWN_EXPANDED_STOP) }
        compose.runOnIdle { expansion.expandTo(GROWN_LAST_STOP) }
        compose.onNodeWithText("From Grace").assertIsDisplayed()
        compose.onNodeWithText("Show original").performScrollTo().assertIsDisplayed()
        compose.runOnIdle { expansion.expandTo(GROWN_EXPANDED_STOP) }
        compose.onNodeWithText("From Grace").assertIsDisplayed()
        compose.onNodeWithText("Move to").assertIsDisplayed()
    }
}
