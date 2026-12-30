package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** What the phone of a theme preview shows is a picture, whatever parts an app puts on it. */
@RunWith(RobolectricTestRunner::class)
class PhonePictureTest {
    @get:Rule
    val compose = createComposeRule()

    private var tapped = false
    private var focused = false
    private var focusedOutside = false
    private lateinit var expansion: PhoneExpansion
    private lateinit var focus: FocusManager

    @Test
    fun aTapOnAPartOfTheScreenGrowsThePhoneInstead() {
        show()
        compose.onNodeWithContentDescription("Preview of the app in this theme").performTouchInput { click(center) }
        compose.runOnIdle {
            assertFalse(tapped)
            assertTrue(expansion.expanded)
        }
    }

    @Test
    fun focusNeverMovesIntoTheScreen() {
        show()
        repeat(MOVES) { compose.runOnIdle { focus.moveFocus(FocusDirection.Next) } }
        compose.runOnIdle {
            assertTrue(focusedOutside, "Focus moves on this page")
            assertFalse(focused)
        }
    }

    private fun show() =
        compose.setContent {
            OtusTheme {
                WithBackDispatcher {
                    expansion = rememberPhoneExpansion()
                    focus = LocalFocusManager.current
                    Column {
                        ThemePhonePreview(OtusPalette.Otus, expansion) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(PART)
                                    .onFocusChanged { if (it.isFocused) focused = true }
                                    .focusable()
                                    .clickable { tapped = true },
                            )
                        }
                        Box(Modifier.size(PART).onFocusChanged { if (it.isFocused) focusedOutside = true }.focusable())
                    }
                }
            }
        }

    private companion object {
        val PART = 100.dp
        const val MOVES = 4
    }
}
