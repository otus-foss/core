package com.otusfoss.core.designsystem.mail.read.elements

import com.otusfoss.core.designsystem.mail.read.html.LocalImage
import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSHTTPURLResponse
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorResourceUnavailable
import platform.Foundation.dataWithBytes
import platform.WebKit.WKURLSchemeHandlerProtocol
import platform.WebKit.WKURLSchemeTaskProtocol
import platform.WebKit.WKWebView
import platform.darwin.NSObject

/**
 * Serves a [page]'s images from the device under the image scheme, which WebKit hands to this
 * handler instead of the network. An image address of this render, by [key], gets the image
 * [read] gives, read off the main thread in [scope], if it is an image the view serves; any other
 * address fails, as does a read that fails or takes too long. WebKit calls the handler on the main
 * thread; stopping a task cancels its read, and a stopped task is never answered.
 */
internal class LocalImageHandler(
    private val page: SandboxedPage,
    private val key: RenderKey,
    private val scope: CoroutineScope,
    private val read: suspend (String) -> LocalImage?,
) : NSObject(),
    WKURLSchemeHandlerProtocol {
    /** The read of each task WebKit started and has not stopped, touched only on the main thread. */
    private val reads = mutableMapOf<WKURLSchemeTaskProtocol, Job>()

    @ObjCSignatureOverride
    override fun webView(
        webView: WKWebView,
        startURLSchemeTask: WKURLSchemeTaskProtocol,
    ) {
        val task = startURLSchemeTask
        val address =
            task.request.URL
                ?.absoluteString
                ?.let { localImageAddress(page, key, it) }
        if (address == null) return fail(task)
        val job =
            scope.launch(Dispatchers.Default, start = CoroutineStart.LAZY) {
                val image = readOrNull(address)
                withContext(Dispatchers.Main) { if (reads.remove(task) != null) answer(task, image) }
            }
        reads[task] = job
        job.invokeOnCompletion { scope.launch(Dispatchers.Main) { reads.remove(task) } }
        job.start()
    }

    /** The image at [address], or null when reading fails or takes too long; cancellation still cancels. */
    private suspend fun readOrNull(address: String): LocalImage? =
        runCatching { withTimeoutOrNull(LOCAL_IMAGE_READ_TIMEOUT) { read(address) } }
            .onFailure { if (it is CancellationException) throw it }
            .getOrNull()

    @ObjCSignatureOverride
    override fun webView(
        webView: WKWebView,
        stopURLSchemeTask: WKURLSchemeTaskProtocol,
    ) {
        reads.remove(stopURLSchemeTask)?.cancel()
    }

    private fun answer(
        task: WKURLSchemeTaskProtocol,
        image: LocalImage?,
    ) {
        val url = task.request.URL
        if (image == null || !image.servable || url == null) return fail(task)
        // No store: WebKit keeps no copy of its own, which would not be encrypted like the device's.
        val headers =
            mapOf<Any?, Any?>(
                "Content-Type" to image.mediaType,
                "Content-Length" to image.bytes.size.toString(),
                "Cache-Control" to "no-store",
                "X-Content-Type-Options" to "nosniff",
            )
        val response =
            NSHTTPURLResponse(uRL = url, statusCode = OK, HTTPVersion = "HTTP/1.1", headerFields = headers)
        task.didReceiveResponse(response)
        task.didReceiveData(image.bytes.toData())
        task.didFinish()
    }

    private fun fail(task: WKURLSchemeTaskProtocol) {
        task.didFailWithError(NSError.errorWithDomain(NSURLErrorDomain, NSURLErrorResourceUnavailable, null))
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ByteArray.toData(): NSData = usePinned { NSData.dataWithBytes(it.addressOf(0), size.toULong()) }

private const val OK = 200L
