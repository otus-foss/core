package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_group
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ContactEntryTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun anEntryWithoutTapsIsReadAsOneElementAndIsNoButton() {
        compose.setContent {
            OtusTheme {
                ContactEntry("Nina Rossi", "Pending", ChipAvatar("NR", colorIndex = 0), taps = null)
            }
        }

        compose.onNodeWithText("Nina Rossi").assertHasNoClickAction()
        compose.onNodeWithText("Pending").assertHasNoClickAction()
    }

    @Test
    fun anEntryWithTapsIsAButton() {
        compose.setContent {
            OtusTheme {
                ContactEntry("Nina Rossi", "Pending", ChipAvatar("NR", colorIndex = 0), EntryTaps({}))
            }
        }

        compose.onNodeWithText("Nina Rossi").assertHasClickAction()
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun aLongBookNameLeavesThePersonsNameAndAddress() {
        val book = ContactRowLabel("Community theatre volunteers and performers", Res.drawable.symbol_group)
        compose.setContent {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 2f)) {
                OtusTheme {
                    ContactEntry(
                        "Ruby Stein",
                        "ruby@example.org",
                        ChipAvatar("RS", colorIndex = 0),
                        EntryTaps({}),
                        end = ContactEntryEnd(label = book),
                    )
                }
            }
        }

        listOf("Ruby Stein", "ruby@example.org").forEach {
            val width =
                compose
                    .onNodeWithText(it, useUnmergedTree = true)
                    .fetchSemanticsNode()
                    .size.width
            assertTrue(width > 200, "$it got $width px")
        }
    }
}
