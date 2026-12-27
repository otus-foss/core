package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

/** The engine the app provides, Darwin in Otus. Ktor's Darwin engine has no retry of its own. */
internal actual fun platformHttpClient(configure: HttpClientConfig<*>.() -> Unit): HttpClient = HttpClient(configure)

/** NSURLSession tells nothing about its connections. */
internal actual fun platformReadsClient(
    http: HttpClient,
    configure: HttpClientConfig<*>.() -> Unit,
): HttpClient = http
