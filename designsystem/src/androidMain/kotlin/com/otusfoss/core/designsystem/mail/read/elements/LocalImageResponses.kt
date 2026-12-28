package com.otusfoss.core.designsystem.mail.read.elements

import android.webkit.WebResourceResponse
import com.otusfoss.core.designsystem.mail.read.html.LOCAL_IMAGE_SCHEME
import com.otusfoss.core.designsystem.mail.read.html.LocalImage
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import java.io.ByteArrayInputStream

/**
 * Answers the requests of a [page] that shows its remote images from the device, from
 * `WebViewClient.shouldInterceptRequest`, which WebView calls on a background thread before any
 * network access. An image address of this render, by [key], gets the image [read] gives, if it is
 * one the view serves. Only the document's own `data:`, `about:`, and `blob:` requests go on as
 * usual; every other request, the image scheme's unknown addresses, a failed or slow read, and web
 * requests among them, gets an empty refusal, so not even WebView's own cache answers it, and
 * `blockNetworkLoads` still holds beneath this.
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
            in OWN_SCHEMES -> null
            else -> refusal()
        }

    /**
     * The image [url] names, or null without one. This thread may block: WebView waits for the
     * answer on a thread of its own, at most [LOCAL_IMAGE_READ_TIMEOUT]. A failure to read leaves the
     * image out instead of ending the app.
     */
    private fun image(url: String): WebResourceResponse? =
        localImageAddress(page, key, url)
            ?.let { address ->
                runCatching {
                    runBlocking {
                        withTimeoutOrNull(
                            LOCAL_IMAGE_READ_TIMEOUT,
                        ) { read(address) }
                    }
                }.getOrNull()
            }?.takeIf { it.servable }
            ?.let { image ->
                WebResourceResponse(image.mediaType, null, OK, "OK", HEADERS, ByteArrayInputStream(image.bytes))
            }
}

/**
 * An empty refusal for a web request that [refuses] turns down, or null to leave [url] to WebView.
 * [refuses] may look the name up, and the sender chose the name, so only a page that [loadsRemote]
 * content asks it.
 */
internal fun refusedRemote(
    url: String,
    loadsRemote: Boolean,
    refuses: (String) -> Boolean,
): WebResourceResponse? =
    url
        .takeIf { loadsRemote && it.substringBefore(':').lowercase() in WEB_SCHEMES && refuses(it) }
        ?.let { refusal() }

private fun refusal(): WebResourceResponse =
    WebResourceResponse("text/plain", null, REFUSED, "Forbidden", HEADERS, ByteArrayInputStream(ByteArray(0)))

private const val OK = 200
private const val REFUSED = 403

/**
 * Keeps WebView from reading an image's bytes as anything but its declared type, and from keeping
 * its own copy of them, which would not be encrypted like the device's.
 */
private val HEADERS = mapOf("X-Content-Type-Options" to "nosniff", "Cache-Control" to "no-store")

/** The schemes of the document's own content, which WebView handles without the network. */
private val OWN_SCHEMES = setOf("data", "about", "blob")

private val WEB_SCHEMES = setOf("http", "https")
