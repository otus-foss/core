package com.otusfoss.core.designsystem.mail.read.elements

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class PreviewPullTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aPullMadeInOneMoveReachesTheParent() {
        var pulled = 0f
        val parent =
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    pulled += available.y
                    return available
                }
            }
        compose.setContent {
            Box(Modifier.nestedScroll(parent)) {
                Box(Modifier.size(400.dp).testTag(PAGE).pullsParentAtTop(remember { HtmlScroll() }))
            }
        }
        compose.onNodeWithTag(PAGE).performTouchInput {
            down(center)
            moveBy(Offset(0f, 130.dp.toPx()))
            up()
        }
        compose.waitForIdle()
        assertTrue(pulled > with(compose.density) { 100.dp.toPx() }, "Pulled $pulled px")
    }

    private companion object {
        const val PAGE = "page"
    }
}
