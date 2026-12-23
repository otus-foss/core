package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_search
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** Which of the bars on screen every hosted bar draws as the front one. */
@RunWith(RobolectricTestRunner::class)
class FrontBarTest {
    @get:Rule
    val compose = createComposeRule()
    private val shown = mutableMapOf<String, String>()
    private var listBar by mutableStateOf<String?>(null)
    private var messageOpen by mutableStateOf(true)

    @Composable
    private fun Bar(label: String) {
        shown[label] =
            rememberFrontBar(BarAction(UiAction(label, Res.drawable.symbol_search) {})).face.targetState.label
    }

    private fun show() =
        compose.setContent {
            Box {
                ActionBarHost(listBar?.let { { Bar(it) } }) {}
                if (messageOpen) ActionBarHost({ Bar("Reply") }) {}
            }
        }

    @Test
    fun aBarThatAppearsUnderAnOpenPageStaysBehindIt() {
        show()
        compose.runOnIdle { listBar = "Show 3" }
        compose.runOnIdle { assertEquals(mapOf("Reply" to "Reply", "Show 3" to "Reply"), shown) }
        compose.runOnIdle { messageOpen = false }
        compose.runOnIdle { assertEquals("Show 3", shown["Show 3"]) }
    }
}
