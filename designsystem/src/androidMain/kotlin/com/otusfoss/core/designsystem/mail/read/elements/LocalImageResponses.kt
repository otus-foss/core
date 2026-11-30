package com.otusfoss.core.designsystem.mail.read.elements

import android.webkit.WebResourceResponse
import com.otusfoss.core.designsystem.mail.read.html.LOCAL_IMAGE_SCHEME
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import kotlinx.coroutines.runBlocking
import java.io.ByteArrayInputStream

/**
 * Answers the requests of a [page] that shows its remote images from the device, from
 * `WebViewClient.shouldInterceptRequest`, which WebView calls on a background thread before any
 * network access. An image address of this render, by [key], gets the image [read] gives; any
 * other request of the image scheme, and every web request, gets an empty refusal, so not even
 * WebView's own cache answers one. Other requests, such as the document's `data:` images, go on as
 * usual, and `blockNetworkLoads` still holds beneath this.
 *
 * `blockNetworkLoads` does not stop a request this answers: WebView asks `shouldInterceptRequest`
 * first, and only a request it leaves unanswered is limited to the cache, or fails, for an unknown
 * scheme.
 */
internal class LocalImageResponses(
    private val page: SandboxedPage,
    private val key: RenderKey,
    private val read: suspend (String) -> LocalImage?,
) {
    fun respond(url: String): WebResourceResponse? =
        when (url.substringBefore(':').lowercase()) {
            LOCAL_IMAGE_SCHEME -> image(url) ?: refusal()
            in WEB_SCHEMES -> refusal()
            else -> null
        }

    /**
     * The image [url] names, or null without one. This thread may block: WebView waits for the
     * answer on a thread of its own. A failure to read leaves the image out instead of ending the app.
     */
    private fun image(url: String): WebResourceResponse? =
        localImageAddress(page, key, url)
            ?.let { address -> runCatching { runBlocking { read(address) } }.getOrNull() }
            ?.let { image -> WebResourceResponse(image.mediaType, null, ByteArrayInputStream(image.bytes)) }

    private fun refusal(): WebResourceResponse =
        WebResourceResponse(
            "text/plain",
            null,
            REFUSED,
            "Forbidden",
            emptyMap(),
            ByteArrayInputStream(ByteArray(0)),
        )
}

private const val REFUSED = 403

private val WEB_SCHEMES = setOf("http", "https", "ws", "wss", "ftp")
