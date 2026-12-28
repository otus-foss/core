package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttp

/**
 * OkHttp, which by default sends a request again after its connection fails, even a POST the
 * server may already have acted on. Only [JmapClient] repeats a request, and only a read-only one.
 */
internal actual fun platformHttpClient(configure: HttpClientConfig<*>.() -> Unit): HttpClient =
    HttpClient(OkHttp) {
        engine { config { retryOnConnectionFailure(false) } }
        configure()
        engine { limitRequestsPerHost() }
    }
