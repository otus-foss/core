package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

// iOS resolves names inside its HTTP stack and web view, so only the callers' name checks apply.
public actual fun externalHttpClient(
    publicOnly: Boolean,
    configure: HttpClientConfig<*>.() -> Unit,
): HttpClient = HttpClient { configure() }

public actual fun leadsIntoLocalNetwork(url: String): Boolean = false
