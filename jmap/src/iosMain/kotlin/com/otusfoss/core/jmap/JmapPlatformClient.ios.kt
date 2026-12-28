package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.darwin.Darwin

/** Darwin, without the system's web cache, which would keep downloads unsealed. It never retries by itself. */
internal actual fun platformHttpClient(configure: HttpClientConfig<*>.() -> Unit): HttpClient =
    HttpClient(Darwin) {
        engine { configureSession { setURLCache(null) } }
        configure()
    }
