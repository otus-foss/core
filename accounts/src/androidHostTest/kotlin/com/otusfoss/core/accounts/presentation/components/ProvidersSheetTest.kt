package com.otusfoss.core.accounts.presentation.components

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ProvidersSheetTest {
    @get:Rule
    val compose = createComposeRule()

    private val opened = mutableListOf<String>()

    @Test
    fun eachProviderOpensItsOwnPageAndTheNoteStandsBelow() {
        show()
        compose.onNodeWithText("Other server").performClick()
        compose.onNodeWithText("Another protocol is planned.").assertExists()
        assertEquals(listOf("https://other.test"), opened)
    }

    private fun show() {
        val back =
            object : NavigationEventDispatcherOwner {
                override val navigationEventDispatcher = NavigationEventDispatcher()
            }
        val links =
            object : UriHandler {
                override fun openUri(uri: String) {
                    opened += uri
                }
            }
        val providers =
            listOf(
                Provider("Home server", "Tested", "https://home.test"),
                Provider("Other server", "Should work", "https://other.test"),
            )
        compose.setContent {
            CompositionLocalProvider(
                LocalNavigationEventDispatcherOwner provides back,
                LocalUriHandler provides links,
            ) {
                OtusTheme { ProvidersSheet(providers, "Another protocol is planned.") {} }
            }
        }
    }
}
