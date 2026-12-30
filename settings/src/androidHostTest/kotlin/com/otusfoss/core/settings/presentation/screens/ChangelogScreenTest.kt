package com.otusfoss.core.settings.presentation.screens

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.otusfoss.core.dateformat.DateFormatPreference
import com.otusfoss.core.dateformat.DateFormatter
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.settings.presentation.DemoChangelog
import com.otusfoss.core.settings.presentation.components.LocalDateFormatter
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChangelogScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var preference by mutableStateOf(DateFormatPreference.DayMonthYearDots)
    private val restoration = StateRestorationTester(compose)

    @Test
    fun theDaysAreHeadingsInTheUsersDateFormat() {
        show()
        compose.onNode(hasText("22 December 2026") and isHeading()).assertIsDisplayed()
        compose.onNodeWithText("Add missing attachment warning").assertIsDisplayed()

        preference = DateFormatPreference.MonthDayYearSlashes

        compose.waitUntilExactlyOneExists(hasText("December 22, 2026") and isHeading())
    }

    @Test
    fun aRecreatedPageStaysWhereItWasScrolled() {
        show()
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(LAST))
        compose.onNodeWithText(LAST).assertIsDisplayed()

        restoration.emulateSavedInstanceStateRestore()

        compose.waitUntilExactlyOneExists(hasText(LAST))
        compose.onNodeWithText(LAST).assertIsDisplayed()
    }

    private fun show() {
        restoration.setContent {
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides rememberNavigationEventDispatcherOwner(parent = null),
                LocalDateFormatter provides DateFormatter(preference),
            ) {
                OtusTheme { ChangelogScreen({ DemoChangelog.file }, onBack = {}) }
            }
        }
        compose.waitUntilAtLeastOneExists(hasText("Rules"))
    }

    private companion object {
        const val LAST = "Keep row 1 still"
    }
}
