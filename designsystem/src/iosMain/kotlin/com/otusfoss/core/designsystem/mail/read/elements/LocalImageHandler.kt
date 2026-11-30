package com.otusfoss.core.designsystem.mail.read.elements

import com.otusfoss.core.designsystem.mail.read.html.RenderKey
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCSignatureOverride
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import platform.Foundation.NSData
import platform.Foundation.NSError
import platform.Foundation.NSURLErrorDomain
import platform.Foundation.NSURLErrorResourceUnavailable
import platform.Foundation.NSURLResponse
import platform.Foundation.dataWithBytes
import platform.WebKit.WKURLSchemeHandlerProtocol
import platform.WebKit.WKURLSchemeTaskProtocol
import platform.WebKit.WKWebView
import platform.darwin.NSObject

/**
 * Serves a [page]'s images from the device under the image scheme, which WebKit hands to this
 * handler instead of the network. An image address of this render, by [key], gets the image
 * [read] gives, read off the main thread in [scope]; any other address fails. WebKit calls the
 * handler on the main thread, and a task it stopped is never answered.
 */
internal class LocalImageHandler(
    private val page: SandboxedPage,
    private val key: RenderKey,
    private val scope: CoroutineScope,
    private val read: suspend (String) -> LocalImage?,
) : NSObject(),
    WKURLSchemeHandlerProtocol {
    private val stopped = mutableSetOf<WKURLSchemeTaskProtocol>()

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
        scope.launch(Dispatchers.Default) {
            val image = runCatching { read(address) }.getOrNull()
            withContext(Dispatchers.Main) { if (!stopped.remove(task)) answer(task, image) }
        }
    }

    @ObjCSignatureOverride
    override fun webView(
        webView: WKWebView,
        stopURLSchemeTask: WKURLSchemeTaskProtocol,
    ) {
        stopped += stopURLSchemeTask
    }

    private fun answer(
        task: WKURLSchemeTaskProtocol,
        image: LocalImage?,
    ) {
        val url = task.request.URL
        if (image == null || image.bytes.isEmpty() || url == null) return fail(task)
        val response =
            NSURLResponse(
                uRL = url,
                MIMEType = image.mediaType,
                expectedContentLength = image.bytes.size.toLong(),
                textEncodingName = null,
            )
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
