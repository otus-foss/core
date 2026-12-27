package com.otusfoss.core.avatar

import com.otusfoss.core.jmap.externalHttpClient
import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpHeaders
import io.ktor.http.URLBuilder
import io.ktor.http.Url
import io.ktor.http.contentLength
import io.ktor.http.takeFrom
import io.ktor.utils.io.readBuffer
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.readByteArray

/**
 * Credential-free client. Checks every redirect, and bounds time, hops, and raster response size.
 * On Android it also refuses a name that resolves into a local network, except the icon proxy's
 * own. With [onlyHost], it requests nothing from any other host, not even after a redirect.
 */
public class HttpAvatarImageLoader(
    engine: HttpClientEngine? = null,
    private val onlyHost: String? = null,
) : AvatarImageLoader,
    AutoCloseable {
    private val http =
        if (engine == null) externalHttpClient(publicOnly = true) { bounded() } else HttpClient(engine) { bounded() }

    /** For the icon proxy's own host, which the user typed and may run at home. */
    private val proxyHttp = if (engine == null) externalHttpClient(publicOnly = false) { bounded() } else http

    override suspend fun websiteIcon(domain: String): AvatarImage? = HttpWebsiteIconSource(this).icon(domain)

    override suspend fun load(url: String): AvatarImage? = image(url, proxyHost = null)

    override suspend fun loadFromProxy(url: String): AvatarImage? =
        image(url, proxyHost = runCatching { Url(url).host }.getOrNull())

    private suspend fun image(
        url: String,
        proxyHost: String?,
    ): AvatarImage? =
        avatarOrNull {
            withTimeoutOrNull(AVATAR_TIMEOUT_MILLIS) { loadRedirects(Url(url), page = false, proxyHost)?.image }
        }

    /** Read only the bounded beginning of HTML, and retain the final URL for relative icon links. */
    internal suspend fun websitePage(url: String): AvatarWebsitePage? =
        nullOnFailure {
            withTimeoutOrNull(AVATAR_TIMEOUT_MILLIS) { loadRedirects(Url(url), page = true)?.page }
        }

    private suspend fun loadRedirects(
        initial: Url,
        page: Boolean,
        proxyHost: String? = null,
    ): ImageResponse? {
        var target = initial
        val visited = mutableSetOf<String>()
        var requests = 0
        while (requests <= MAX_REDIRECTS) {
            if (!target.isAllowed() || !visited.add(target.toString())) break
            requests++
            val client = if (target.host.equals(proxyHost, ignoreCase = true)) proxyHttp else http
            val result = client.prepareGet(target).execute { response -> readResponse(response, target, page) }
            val location = result.location ?: return result
            target = target.resolving(location).build()
        }
        return null
    }

    private fun Url.isAllowed(): Boolean =
        isPublicImageUrl() && (onlyHost == null || host.equals(onlyHost, ignoreCase = true))

    private suspend fun readResponse(
        response: HttpResponse,
        target: Url,
        page: Boolean,
    ): ImageResponse {
        val type =
            response.headers[HttpHeaders.ContentType]
                ?.substringBefore(';')
                ?.trim()
                ?.lowercase()
        return when {
            response.status.value in REDIRECTS -> ImageResponse(location = response.headers[HttpHeaders.Location])
            response.status.value !in SUCCESS -> ImageResponse()
            page && type == "text/html" -> ImageResponse(page = readPage(response, target))
            !page && type in RASTER_TYPES -> ImageResponse(readImage(response))
            else -> ImageResponse()
        }
    }

    private class ImageResponse(
        val image: AvatarImage? = null,
        val location: String? = null,
        val page: AvatarWebsitePage? = null,
    )

    override fun close() {
        http.close()
        proxyHttp.close()
    }

    private companion object {
        val SUCCESS = 200..299

        /** Of an animated GIF, the apps draw the first picture. */
        val RASTER_TYPES =
            setOf("image/png", "image/jpeg", "image/gif", "image/webp", "image/x-icon", "image/vnd.microsoft.icon")
        const val MAX_REDIRECTS = 3
        val REDIRECTS = setOf(301, 302, 303, 307, 308)
    }
}

/** No redirect is followed by the engine, and both timeouts are short. */
private fun HttpClientConfig<*>.bounded() {
    followRedirects = false
    expectSuccess = false
    install(HttpTimeout) {
        connectTimeoutMillis = AVATAR_TIMEOUT_MILLIS
        requestTimeoutMillis = AVATAR_TIMEOUT_MILLIS
    }
}

private suspend fun readPage(
    response: HttpResponse,
    target: Url,
): AvatarWebsitePage =
    AvatarWebsitePage(
        target.toString(),
        html =
            response
                .bodyAsChannel()
                .readBuffer(MAX_HTML_BYTES)
                .readByteArray()
                .decodeToString(),
    )

private suspend fun readImage(response: HttpResponse): AvatarImage? {
    if ((response.contentLength() ?: 0) > MAX_AVATAR_BYTES) return null
    return response
        .bodyAsChannel()
        .readBuffer(MAX_AVATAR_BYTES + 1)
        .readByteArray()
        .takeIf { it.isNotEmpty() && it.size <= MAX_AVATAR_BYTES }
        ?.let(::AvatarImage)
}

private const val AVATAR_TIMEOUT_MILLIS = 5_000L
private const val MAX_HTML_BYTES = 64 * 1024L

/** [reference] resolved against this URL, as a link on its page: without this URL's query or fragment. */
internal fun Url.resolving(reference: String): URLBuilder =
    URLBuilder()
        .takeFrom(this)
        .apply {
            parameters.clear()
            fragment = ""
            takeFrom(reference)
        }

internal class AvatarWebsitePage(
    val url: String,
    val html: String,
)

/** Limits each image and the service's worst-case encoded cache to 32 MiB at default capacity. */
public const val MAX_AVATAR_BYTES: Long = 512L * 1024
