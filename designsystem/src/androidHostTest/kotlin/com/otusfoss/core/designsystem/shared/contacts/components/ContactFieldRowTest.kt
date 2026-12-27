package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.otusfoss.core.designsystem.screenshot.ROBOLECTRIC_DEFAULT_DEVICE
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.people.ContactTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.Test
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = ROBOLECTRIC_DEFAULT_DEVICE)
@GraphicsMode(GraphicsMode.Mode.LEGACY)
class ContactFieldRowTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theLabelStarAndRemoveButtonsHaveSeparateFullSizeTargets() {
        compose.setContent {
            ContactFieldRow(
                value = "ada@example.com",
                onValueChange = {},
                description = "Email 1",
                look = ContactFieldLook(label = "Work", labelChoices = emptyList()),
                modifier = Modifier.width(360.dp),
                primary = PrimaryStar(on = true, onClick = {}),
                onRemove = {},
            )
        }
        val targets =
            listOf("Email 1 label: Work. Change", "Email 1 is primary", "Remove Email 1").map {
                compose.onNodeWithContentDescription(it).getBoundsInRoot()
            }

        targets.forEach { bounds ->
            assertTrue(bounds.width >= Sizes.touchTarget, "$bounds is narrower than a touch target")
            assertTrue(bounds.height >= Sizes.touchTarget, "$bounds is shorter than a touch target")
        }
        targets.zipWithNext().forEach { (first, second) ->
            assertTrue(!first.overlaps(second), "$first overlaps $second")
        }
    }

    @Test
    fun aLongLabelLeavesTheFieldAndItsButtonsInReach() {
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 2f)) {
                ContactFieldRow(
                    value = "ada@example.com",
                    onValueChange = {},
                    description = "Email 2",
                    look = ContactFieldLook(label = "Accounting department", labelChoices = emptyList()),
                    modifier = Modifier.width(296.dp),
                    primary = PrimaryStar(on = false, onClick = {}),
                    onRemove = {},
                )
            }
        }

        val field = compose.onNodeWithContentDescription("Email 2").getBoundsInRoot()
        assertTrue(field.width >= ContactTokens.fieldMinWidth, "$field is too narrow to type in")
        listOf("Make Email 2 primary", "Remove Email 2").forEach {
            val bounds = compose.onNodeWithContentDescription(it).getBoundsInRoot()
            assertTrue(bounds.width >= Sizes.touchTarget, "$it at $bounds is narrower than a touch target")
        }
    }
}

private fun DpRect.overlaps(other: DpRect): Boolean =
    left < other.right && other.left < right && top < other.bottom && other.top < bottom
