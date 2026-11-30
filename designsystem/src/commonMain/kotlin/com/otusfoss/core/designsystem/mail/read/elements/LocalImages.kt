package com.otusfoss.core.designsystem.mail.read.elements

import com.otusfoss.core.designsystem.mail.read.html.RenderKey

/** Where one remote image of a document stands on the device, for [HtmlView]'s [LocalImages]. */
public enum class LocalImageState {
    /** Kept on the device; the view shows it from there. */
    Cached,

    /** Waiting for a download that runs elsewhere; the view shows a waiting placeholder. */
    Queued,

    /** The download gave up; the view shows an unavailable placeholder. */
    Failed,

    /** Never asked for; the view shows the blocked placeholder, as without local images. */
    NotQueued,
}

/** An image's [bytes] as kept on the device, with its [mediaType], such as `image/png`. */
public class LocalImage(
    public val bytes: ByteArray,
    public val mediaType: String,
)

/**
 * The remote images an [HtmlView] shows from the device instead of the network: each image address
 * the document names, with its state, and [read], which gives a [LocalImageState.Cached] image's
 * bytes, or null when they are gone. An address missing from [states] counts as
 * [LocalImageState.NotQueued].
 *
 * An image's address is its `src`, or the first `srcset` candidate of an image without one, with
 * `&amp;`, `&quot;`, and `&#39;` read as a browser reads them and the ends trimmed.
 *
 * The view calls [read] only when its web view asks for an image of the page, on a background
 * thread, and never for an address that is not [LocalImageState.Cached]. It must not reach the
 * network. Only a change of [states] builds the page again; a new [read] alone does not.
 */
public class LocalImages(
    public val states: Map<String, LocalImageState>,
    public val read: suspend (address: String) -> LocalImage?,
)

/**
 * The remote address of the image [page] loads from [url], when [url] is one of the image
 * addresses of render [key] that the page uses, or null for any other, such as one the message
 * wrote itself.
 */
internal fun localImageAddress(
    page: SandboxedPage,
    key: RenderKey,
    url: String,
): String? = key.imageIndex(url)?.let(page.imageAddresses::getOrNull)
