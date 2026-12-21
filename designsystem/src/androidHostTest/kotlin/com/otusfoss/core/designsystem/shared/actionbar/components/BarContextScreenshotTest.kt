package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_send
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.people.components.DemoPeople
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** An [ActionBar] with a [BarContext] still runs its primary action. */
@RunWith(RobolectricTestRunner::class)
class BarContextScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun shellRunsPrimary() {
        var sent = 0
        compose.setContent {
            ActionBar(
                BarAction(UiAction("Send", Res.drawable.symbol_send) { sent++ }),
                context = BarContext("Ada Lovelace", BarToken.Person(DemoPeople.ada)),
            )
        }
        compose.onNodeWithContentDescription("Send, Ada Lovelace").performClick()
        assertEquals(1, sent)
    }
}
