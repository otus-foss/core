package com.otusfoss.core.designsystem.shared.pages.components

import android.graphics.Insets
import android.view.View
import android.view.WindowInsets
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.OtusTheme
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals

/** A phone on its side has its cutout on one side of the page. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w892dp-h412dp-land-xhdpi")
class PageInsetsTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aListAcrossTheInsetReachesBothSidesOfTheScreen() {
        show(cutout = CUTOUT)
        val screen = compose.onRoot().getBoundsInRoot()
        val list = compose.onNodeWithTag(LIST).getBoundsInRoot()
        assertEquals(screen.left to screen.right, list.left to list.right)
    }

    @Test
    fun itsRowsStayClearOfTheCutout() {
        show(cutout = CUTOUT)
        val screen = compose.onRoot().getBoundsInRoot()
        val row = compose.onNodeWithTag(ROW).getBoundsInRoot()
        assertEquals(CUTOUT + PageTokens.pageInset to screen.right - PageTokens.pageInset, row.left to row.right)
    }

    private fun show(cutout: Dp) {
        lateinit var view: View
        compose.setContent {
            view = LocalView.current
            OtusTheme {
                Box(Modifier.pageSideInset()) {
                    Box(Modifier.acrossPageInset().fillMaxWidth().testTag(LIST)) {
                        Box(
                            Modifier
                                .padding(pageSidePadding())
                                .fillMaxWidth()
                                .height(ROW_HEIGHT)
                                .testTag(ROW),
                        )
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.runOnUiThread {
            val px = (cutout.value * view.resources.displayMetrics.density).toInt()
            val insets =
                WindowInsets
                    .Builder()
                    .setInsets(WindowInsets.Type.displayCutout(), Insets.of(px, 0, 0, 0))
                    .build()
            view.dispatchApplyWindowInsets(insets)
        }
        compose.waitForIdle()
    }

    private companion object {
        const val LIST = "list"
        const val ROW = "row"
        val CUTOUT = 40.dp
        val ROW_HEIGHT = 48.dp
    }
}
