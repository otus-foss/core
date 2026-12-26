package com.otusfoss.core.settings.presentation.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.settings.data.otusLicense
import com.otusfoss.core.settings.presentation.DemoSoftware
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class LicenseScreensTest {
    @get:Rule
    val compose = createComposeRule()

    private val restoration = StateRestorationTester(compose)
    private val opened = mutableListOf<String>()

    @Test
    fun theRowsOpenTheSourceCodeAndTheOtherSoftware() {
        showLicense()

        compose.onNodeWithText(SOURCE_CODE_TITLE).performClick()
        compose.onNodeWithText(OTHER_SOFTWARE_TITLE).performClick()

        assertEquals(listOf(SOURCE, OTHER_SOFTWARE_TITLE), opened)
    }

    @Test
    fun thePageHoldsTheWholeLicenseAndThePermission() {
        showLicense()
        scrollTo("why-not-lgpl.html")
        scrollTo("Additional permission for app stores")
        compose.onNode(hasText("Additional permission for app stores") and isHeading()).assertIsDisplayed()
    }

    @Test
    fun aRecreatedPageStaysWhereItWasScrolled() {
        showLicense()
        scrollTo(FAR_DOWN)

        restoration.emulateSavedInstanceStateRestore()

        compose.waitUntilExactlyOneExists(hasText(FAR_DOWN), WAIT_MILLIS)
        compose.onNodeWithText(FAR_DOWN).assertIsDisplayed()
    }

    @Test
    fun aRowOpensTheSoftwareByItsName() {
        show { OtherSoftwareScreen({ DemoSoftware.list }, opened::add, onBack = {}) }
        compose.waitUntilExactlyOneExists(hasText("OkHttp"), WAIT_MILLIS)

        compose.onNodeWithText("OkHttp").performClick()

        assertEquals(listOf("OkHttp"), opened)
    }

    @Test
    fun aSoftwarePageShowsTheCopyrightOverTheLicense() {
        show { SoftwareLicenseScreen("OkHttp", { DemoSoftware.list }, onBack = {}) }
        compose.waitUntilExactlyOneExists(hasText("Copyright 2019 Square, Inc."), WAIT_MILLIS)

        scrollTo("END OF TERMS AND CONDITIONS")
    }

    private fun showLicense() {
        show { LicenseScreen(::otusLicense, SOURCE, { opened += OTHER_SOFTWARE_TITLE }, onBack = {}) }
        compose.waitUntilExactlyOneExists(hasText(SOURCE_CODE_TITLE), WAIT_MILLIS)
    }

    private fun show(page: @Composable () -> Unit) =
        restoration.setContent {
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides rememberNavigationEventDispatcherOwner(parent = null),
                LocalUriHandler provides
                    object : UriHandler {
                        override fun openUri(uri: String) {
                            opened += uri
                        }
                    },
            ) { OtusTheme(content = page) }
        }

    private fun scrollTo(text: String) {
        compose.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text, substring = true))
    }

    private companion object {
        // The text comes from a background thread, which a busy machine can keep waiting for seconds.
        const val WAIT_MILLIS = 20_000L

        const val SOURCE = "https://example.org/source"
        const val FAR_DOWN = "15. Disclaimer of Warranty."
    }
}
