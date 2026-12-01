package com.otusfoss.core.designsystem.mail.read.html

/**
 * A page whose remote images show from the device: its [html], and the remote address of each
 * image it loads under its render key's image addresses, by index.
 */
internal class LocalImagePage(
    val html: String,
    val addresses: List<String>,
)

/**
 * [html] with its remote images shown from the device, by each image address's state in
 * [states], for a page that loads nothing from the network:
 *
 * - a [LocalImageState.Cached] image loads from one of the [key]'s image addresses, which only
 *   this render knows, so the message cannot name one itself;
 * - a [LocalImageState.Queued] or [LocalImageState.Failed] one becomes a placeholder that says
 *   so; with [placeholders], a failed one links to the [key]'s show images link;
 * - any other remote image becomes the blocked placeholder with [placeholders], and stays as it is,
 *   blocked, without them.
 *
 * Every image loses its `srcset` and `sizes`, and every `<source>` element, such as a picture's
 * alternates, becomes inert, so no candidate other than the chosen address can load. Only real
 * start tags count, found in one linear scan, as in [withImagePlaceholders].
 */
internal fun withLocalImages(
    html: String,
    states: Map<String, LocalImageState>,
    key: RenderKey,
    placeholders: Boolean,
): LocalImagePage {
    val document = html.replace(SOURCE_TAG, "<otus-inert-source")
    val images =
        scanHtml(document)
            .tags
            .filter { it.name == "img" && !it.closing }
    val addresses =
        images
            .mapNotNull(::imageAddress)
            .filter { states[it] == LocalImageState.Cached }
            .distinct()
    val edits =
        images.mapNotNull { tag ->
            val address = imageAddress(tag)
            val state = address?.let(states::get) ?: LocalImageState.NotQueued
            val placeholder = placeholderFor(state, address != null, placeholders)
            // A waiting image offers nothing to tap: its download is already on its way.
            val link = placeholders && placeholder != ImagePlaceholder.Queued
            when {
                state == LocalImageState.Cached -> imageTag(tag, key.imageUrl(addresses.indexOf(address)))
                placeholder != null -> imagePlaceholder(tag, key, placeholder, link)
                tag.attributes.keys.any { it in ALTERNATES } -> imageTag(tag, src = null)
                else -> null
            }?.let { HtmlEdit(tag.start, tag.end, it) }
        }
    return LocalImagePage(document.withEdits(edits), addresses)
}

/** The placeholder for an image in [state], or null to keep it as it is. */
private fun placeholderFor(
    state: LocalImageState,
    remote: Boolean,
    placeholders: Boolean,
): ImagePlaceholder? =
    when {
        !remote -> null
        state == LocalImageState.Queued -> ImagePlaceholder.Queued
        state == LocalImageState.Failed -> ImagePlaceholder.Failed
        state == LocalImageState.NotQueued && placeholders -> ImagePlaceholder.Blocked
        else -> null
    }

/**
 * The image [tag] written again without its alternates, and with [src] in place of its own when
 * given. Each attribute keeps its value as written, in double quotes.
 */
private fun imageTag(
    tag: HtmlTag,
    src: String?,
): String {
    val kept = tag.attributes.filterKeys { it !in ALTERNATES && (src == null || it != "src") }
    val attributes =
        kept.entries.joinToString("") { (name, value) -> " $name=\"${value.replace("\"", "&quot;")}\"" }
    return "<img" + (src?.let { " src=\"$it\"" } ?: "") + attributes + ">"
}

/** The attributes that offer an image other addresses than its `src`. */
private val ALTERNATES = setOf("srcset", "sizes")

/** A `<source>` start tag: the tag name ends at whitespace, `/`, or `>`, in any case, as in [inertLinks]. */
private val SOURCE_TAG = Regex("<source(?=[\\s/>])", RegexOption.IGNORE_CASE)
