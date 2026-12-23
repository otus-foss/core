package com.otusfoss.core.designsystem.mail.read.html

/**
 * [html] sealed as the Read view seals a message whose remote content is off, for a view that
 * shows it outside the Read view, such as a print: it loads nothing from the network, DNS
 * prefetching is off, its `<link>` elements are inert, and its frames, plugins, and forms do
 * nothing, as [inertFramesAndForms] describes.
 */
public fun offlineHtml(html: String): String = policyHead(loadRemote = false) + inertLinks(inertFramesAndForms(html))

/**
 * The Content Security Policy that blocks every outside resource except, with [loadRemote],
 * images, styles, and fonts, and without it the DNS-prefetch switch. What a mail links over `http:`
 * loads over `https:`, since the platforms block unencrypted requests. With [localImages], images
 * may also come from the device, under [LOCAL_IMAGE_SCHEME], and nothing else may. It goes before
 * the document's own markup, so nothing loads before the policy applies.
 */
internal fun policyHead(
    loadRemote: Boolean,
    localImages: Boolean = false,
): String {
    val remote = if (loadRemote) " http: https:" else ""
    val local = if (localImages && !loadRemote) " $LOCAL_IMAGE_SCHEME:" else ""
    val policy =
        "default-src 'none'; img-src data:$remote$local; style-src 'unsafe-inline'$remote; " +
            "font-src data:$remote; form-action 'none'" + if (loadRemote) "; upgrade-insecure-requests" else ""
    val prefetch = if (loadRemote) "" else "<meta http-equiv=\"x-dns-prefetch-control\" content=\"off\">"
    return "<meta http-equiv=\"Content-Security-Policy\" content=\"$policy\">$prefetch"
}

/**
 * [html] with its `<link>` elements renamed so they load nothing. The policy does not cover
 * `dns-prefetch` or `preconnect` hints, which would otherwise reach the sender's server.
 */
internal fun inertLinks(html: String): String = html.replace(LINK_TAG, "<otus-inert-link")

/** An HTML `<link>` start tag: the tag name ends at whitespace, `/`, or `>`, in any case. */
private val LINK_TAG = Regex("<link(?=[\\s/>])", RegexOption.IGNORE_CASE)
