package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

/**
 * The engine the app provides, Darwin in Otus. Ktor's Darwin engine has no retry of its own. It
 * ignores [idle]: NSURLSession keeps its connections itself, and nothing on iOS asks to close them.
 */
internal actual fun platformHttpClient(
    idle: IdleConnections,
    configure: HttpClientConfig<*>.() -> Unit,
): HttpClient = HttpClient(configure)
