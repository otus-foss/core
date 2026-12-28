package com.otusfoss.core.settings.presentation.screens

import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.settings.domain.Contributor
import com.otusfoss.core.settings.presentation.ContributorsState
import com.otusfoss.core.settings.presentation.DemoContributors
import com.otusfoss.core.settings.presentation.DemoSource
import com.otusfoss.core.settings.presentation.WaitingSource
import com.otusfoss.core.settings.presentation.components.contributed
import com.otusfoss.core.settings.presentation.contributorsState
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
class ContributorsScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val opened = mutableListOf<String>()
    private var browser: (String) -> Unit = { opened += it }

    @Test
    fun aTapOpensThePersonAndTheButtonTheirProfile() {
        show(contributorsState(DemoSource(DemoContributors.two)))
        compose.onNodeWithContentDescription("mira-solberg, 740 contributions").performClick()
        compose.onNodeWithText("mira-solberg").assertIsDisplayed()
        compose.onNodeWithText("740 contributions").assertIsDisplayed()
        compose.onNodeWithText("Open GitHub profile").performClick()
        assertEquals(listOf("https://github.com/mira-solberg"), opened)
    }

    @Test
    fun oneContributionIsNoPlural() {
        show(contributorsState(DemoSource(DemoContributors.two)))
        compose.onNodeWithContentDescription("tobiaskern, 1 contribution").performClick()
        compose.onNodeWithText("1 contribution").assertIsDisplayed()
    }

    @Test
    fun aDeviceWithoutABrowserKeepsTheSheetOpen() {
        browser = { throw IllegalArgumentException("no app opens it") }
        show(contributorsState(DemoSource(DemoContributors.two)))
        compose.onNodeWithContentDescription("tobiaskern, 1 contribution").performClick()
        compose.onNodeWithText("Open GitHub profile").performClick()
        compose.onNodeWithText("Open GitHub profile").assertIsDisplayed()
    }

    @Test
    fun screenReadersGoFromMostToFewestAndEveryFaceCanBeTouched() {
        show(contributorsState(DemoSource(DemoContributors.hundred)))
        DemoContributors.hundred.forEachIndexed { index, person ->
            val face = compose.onNodeWithContentDescription(person.spoken)
            face.assertWidthIsAtLeast(48.dp).assertHeightIsAtLeast(48.dp)
            assertEquals(
                index.toFloat(),
                face.fetchSemanticsNode().config.getOrNull(SemanticsProperties.TraversalIndex),
            )
        }
        compose
            .onNodeWithContentDescription(
                DemoContributors.hundred.last().spoken,
            ).performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    fun aFailureOffersToTryAgain() {
        val source = DemoSource(people = null)
        show(contributorsState(source))
        compose.onNodeWithText("Couldn't load the contributors").assertIsDisplayed()
        compose.onNodeWithText("Check your connection, or try again later.").assertIsDisplayed()
        source.people = DemoContributors.two
        compose.onNodeWithText("Try again").performClick()
        compose.onNodeWithContentDescription("tobiaskern, 1 contribution").assertIsDisplayed()
        compose.onNodeWithText("Try again").assertDoesNotExist()
    }

    @Test
    fun theLoadingCirclesSpeakAsOne() {
        show(contributorsState(WaitingSource))
        compose.onNodeWithContentDescription("Loading").assertIsDisplayed()
    }

    @Test
    fun thePageComesBackWithTheSameStateAtOnce() {
        val source = DemoSource(DemoContributors.two)
        val state = contributorsState(source)
        var shown by mutableStateOf(true)
        show(state) { shown }
        shown = false
        compose.waitForIdle()
        source.people = null
        compose.mainClock.autoAdvance = false
        compose.runOnUiThread { shown = true }
        compose.waitForIdle()
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("tobiaskern, 1 contribution").assertIsDisplayed()
        compose.onNodeWithContentDescription("Loading").assertDoesNotExist()
    }

    private val Contributor.spoken get() = "$login, $contributed"

    private fun show(
        state: ContributorsState,
        shown: () -> Boolean = { true },
    ) = compose.setContent {
        CompositionLocalProvider(
            LocalNavigationEventDispatcherOwner provides rememberNavigationEventDispatcherOwner(parent = null),
            LocalUriHandler provides
                object : UriHandler {
                    override fun openUri(uri: String) = browser(uri)
                },
        ) {
            OtusTheme { if (shown()) ContributorsScreen(state, onBack = {}) }
        }
    }
}
