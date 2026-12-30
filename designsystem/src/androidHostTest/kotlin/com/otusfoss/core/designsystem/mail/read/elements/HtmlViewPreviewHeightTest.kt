package com.otusfoss.core.designsystem.mail.read.elements

import android.view.View.MeasureSpec
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.OtusTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowWebView
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

/** How tall a preview's [HtmlView] is: its text and the room under it, without the document's spare room. */
@RunWith(RobolectricTestRunner::class)
@Config(shadows = [PageTallWebView::class])
class HtmlViewPreviewHeightTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val density get() = compose.density.density
    private var height = 0

    @Before
    fun reset() {
        PageTallWebView.view = null
    }

    /** Shows a page whose text is [text] CSS pixels tall, drawn at the screen's density. */
    private fun show(text: Int) {
        PageTallWebView.pageHeight = ((text + documentRoomBelow) * density).toInt()
        compose.setContent {
            OtusTheme {
                // The activity makes its own content as tall as the screen.
                Box {
                    HtmlView(
                        "<p>Hello</p>",
                        loadRemote = false,
                        {},
                        Modifier.heightIn(max = MAX.dp).onSizeChanged { height = it.height },
                        insets = PaddingValues(bottom = ROOM.dp),
                        preview = true,
                    )
                }
            }
        }
        compose.waitUntil(WAIT_MILLIS) { PageTallWebView.view != null }
        compose.waitForIdle()
    }

    @Test
    fun aShortPageIsAsTallAsItsTextAndRoom() {
        show(SHORT)

        assertEquals(((SHORT + ROOM) * density).toInt(), height)
    }

    @Test
    fun aPageZoomedOutToFitIsStillAsTallAsItsTextAndRoom() {
        show(SHORT)
        val scale = density / 2

        compose.runOnUiThread {
            val view = checkNotNull(PageTallWebView.view)
            PageTallWebView.pageHeight = ((SHORT + documentRoomBelow) * scale).toInt()
            view.webViewClient.onScaleChanged(view, density, scale)
        }
        compose.waitForIdle()

        assertEquals((SHORT * scale + ROOM * density).toInt(), height)
    }

    @Test
    fun aLongPageStopsAtTheHeightItMayTake() {
        show(LONG)

        assertEquals((MAX * density).toInt(), height)
    }

    private companion object {
        const val SHORT = 120
        const val LONG = 2_000
        const val MAX = 300
        const val ROOM = 8
        const val WAIT_MILLIS = 5_000L
    }
}

/** A web view that is as tall as its page where it may choose, as the platform's is. */
@Implements(WebView::class)
class PageTallWebView : ShadowWebView() {
    @Implementation
    override fun loadDataWithBaseURL(
        baseUrl: String?,
        data: String?,
        mimeType: String?,
        encoding: String?,
        historyUrl: String?,
    ) {
        view = realView as WebView
        super.loadDataWithBaseURL(baseUrl, data, mimeType, encoding, historyUrl)
    }

    @Implementation
    protected fun onMeasure(
        widthSpec: Int,
        heightSpec: Int,
    ) {
        val most = MeasureSpec.getSize(heightSpec)
        val height =
            when (MeasureSpec.getMode(heightSpec)) {
                MeasureSpec.EXACTLY -> most
                MeasureSpec.AT_MOST -> minOf(pageHeight, most)
                else -> pageHeight
            }
        ReflectionHelpers.callInstanceMethod<Any?>(
            realView,
            "setMeasuredDimension",
            ClassParameter.from(Int::class.javaPrimitiveType, MeasureSpec.getSize(widthSpec)),
            ClassParameter.from(Int::class.javaPrimitiveType, height),
        )
    }

    companion object {
        var pageHeight = 0
        var view: WebView? = null
    }
}
