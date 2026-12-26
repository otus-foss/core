package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

/**
 * The HTTP client a [JmapClient] owns when no engine is injected, with [configure] applied. It never
 * sends a request again by itself: JMAP has no idempotency keys, so a repeated `/set` or submission
 * can act twice. Once [idle] is outdated, its next request first closes the idle connections.
 */
internal expect fun platformHttpClient(
    idle: IdleConnections,
    configure: HttpClientConfig<*>.() -> Unit,
): HttpClient
