package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

/**
 * The HTTP client a [JmapClient] owns when no engine is injected, with [configure] applied. It never
 * sends a request again by itself: JMAP has no idempotency keys, so a repeated `/set` or submission
 * can act twice.
 */
internal expect fun platformHttpClient(configure: HttpClientConfig<*>.() -> Unit): HttpClient
