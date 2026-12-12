package com.otusfoss.core.designsystem.mail.read.html

/** Where one remote image of a document stands on the device, for `HtmlView`'s [LocalImages]. */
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

/**
 * An image's [bytes] as kept on the device, with its [mediaType], such as `image/png`. The view
 * serves only a JPEG, PNG, GIF, WebP, or AVIF image with bytes; any other, such as an SVG, which
 * could hold markup, it refuses.
 */
public class LocalImage(
    public val bytes: ByteArray,
    public val mediaType: String,
) {
    /** Whether the view serves this image: a raster type it allows, with bytes. */
    internal val servable: Boolean get() = bytes.isNotEmpty() && mediaType.lowercase() in RASTER_TYPES
}

/** The media types of the raster images the view serves from the device. */
private val RASTER_TYPES = setOf("image/jpeg", "image/png", "image/gif", "image/webp", "image/avif")

/**
 * The remote images an `HtmlView` shows from the device instead of the network: each image address
 * the document names, with its state, and [read], which gives a [LocalImageState.Cached] image's
 * bytes, or null when they are gone. An address missing from [states] counts as
 * [LocalImageState.NotQueued].
 *
 * An image's address is the one [shownImageAddresses] gives for it.
 *
 * The view calls [read] only when its web view asks for an image of the page, on a background
 * thread, and never for an address that is not [LocalImageState.Cached]. It must not reach the
 * network. Only a change of [states] builds the page again; a new [read] alone does not.
 */
public class LocalImages(
    public val states: Map<String, LocalImageState>,
    public val read: suspend (address: String) -> LocalImage?,
)
