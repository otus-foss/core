package com.otusfoss.core.designsystem.mail.read.html

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/**
 * Names that one rendered document uses and its own markup cannot guess: the link its image
 * placeholders open, which `HtmlView` accepts only exactly, the marks on its links, the addresses of the images it shows
 * from the device, and the prefix of its added classes, so the message's style sheets cannot
 * select them.
 */
internal class RenderKey(
    nonce: String,
) {
    val showImagesUrl: String = "otus-images:show?k=$nonce"
    private val prefix = "otus-$nonce-"
    private val imagePrefix = "$LOCAL_IMAGE_SCHEME://$nonce/"

    private val linkMark = "otus-$nonce-"

    /** What the page adds to the address of its [index]th marked link. */
    fun linkMark(index: Int): String = "#$linkMark$index"

    /** [url] as it was before its [linkMark], and the index the mark names, or null without a mark. */
    fun withoutLinkMark(url: String): Pair<String, Int>? {
        // The last `#` belongs to the mark. Some engines escape one that follows another.
        val address = listOf("#", "%23").firstNotNullOfOrNull { sign -> url.beforeLast(sign + linkMark) } ?: return null
        return url.substringAfterLast(linkMark).toIntOrNull()?.let { address to it }
    }

    private fun String.beforeLast(mark: String): String? = lastIndexOf(mark).takeIf { it >= 0 }?.let { take(it) }

    fun className(name: String): String = prefix + name

    /** The address the page loads the device's copy of its [index]th local image from. */
    fun imageUrl(index: Int): String = imagePrefix + index

    /** The index [url] names when it is one of this render's [imageUrl]s, written exactly so, or null. */
    fun imageIndex(url: String): Int? =
        url
            .takeIf { it.startsWith(imagePrefix) }
            ?.substring(imagePrefix.length)
            ?.takeIf { index -> index.isNotEmpty() && index.length <= MAX_INDEX_DIGITS && index.all(Char::isDigit) }
            ?.takeIf { index -> index == "0" || !index.startsWith('0') }
            ?.toInt()
}

/** The scheme of the images a page shows from the device, which only `HtmlView` serves. */
internal const val LOCAL_IMAGE_SCHEME = "otus-image"

private const val MAX_INDEX_DIGITS = 6

@OptIn(ExperimentalUuidApi::class)
internal fun newRenderKey(): RenderKey = RenderKey(Uuid.random().toHexString())

/** Whether [url] is a placeholder's request to show the blocked images of the document [key] rendered. */
internal fun isShowImagesLink(
    url: String,
    key: RenderKey,
): Boolean = url == key.showImagesUrl
