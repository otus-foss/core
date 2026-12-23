package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** A sheet's title and the actions beside it, which share one line. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h760dp-xhdpi")
class SheetHeaderTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theTitleIsCenteredWhileItFitsBesideTheActions() {
        show("New calendar", action = "Create")
        val title = bounds("New calendar")
        assertEquals(180.dp.value, (title.left + title.width / 2).value, absoluteTolerance = 0.5f)
    }

    @Test
    fun aTitleInLargeTextStaysClearOfTheAction() {
        RuntimeEnvironment.setFontScale(2f)
        show("Default calendar", action = "Done")
        assertTrue(bounds("Default calendar").right <= bounds("Done").left)
    }

    @Test
    fun aTitleInLargeTextStaysClearOfBothActions() {
        RuntimeEnvironment.setFontScale(2f)
        show("Default calendar", action = "Done", leading = "Clear")
        assertTrue(bounds("Clear").right <= bounds("Default calendar").left)
        assertTrue(bounds("Default calendar").right <= bounds("Done").left)
    }

    private fun show(
        title: String,
        action: String,
        leading: String? = null,
    ) = compose.setContent {
        OtusTheme {
            SheetFrame(
                title,
                onDismiss = {},
                done = UiAction(action, onClick = {}),
                leadingAction = leading?.let { label -> { done -> SheetHeaderAction(label, done) } },
                doneIcon = null,
            ) {}
        }
    }

    private fun bounds(text: String) = compose.onNodeWithText(text).getBoundsInRoot()
}
