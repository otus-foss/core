package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

/**
 * The HTTP client a [JmapClient] owns when no engine is injected, with [configure] applied. It never
 * sends a request again by itself: JMAP has no idempotency keys, so a repeated `/set` or submission
 * can act twice.
 */
internal expect fun platformHttpClient(configure: HttpClientConfig<*>.() -> Unit): HttpClient

/**
 * The client for requests that only read, which may take connections from the same pool as [http]. It ends a
 * request early when its connection turns out dead, where the platform can tell; elsewhere it is [http].
 */
internal expect fun platformReadsClient(
    http: HttpClient,
    configure: HttpClientConfig<*>.() -> Unit,
): HttpClient
