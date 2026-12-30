package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.screenshot.screenshot
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class SearchFieldScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun placeholder() = compose.screenshot("search_field_placeholder") { SearchField("", {}, "Search Inbox", WIDTH) }

    @Test
    fun query() =
        compose.screenshot("search_field_query") { SearchField("receipts from Ada", {}, "Search Inbox", WIDTH) }

    @Test
    fun aQueryThatDoesNotFitFades() =
        compose.screenshot("search_field_long_query") {
            SearchField("receipts from Ada and everyone at the gallery", {}, "Search Inbox", WIDTH)
        }

    private companion object {
        val WIDTH = Modifier.width(240.dp)
    }
}
