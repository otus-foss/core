package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.http.Url
import okhttp3.Dns
import java.net.InetAddress
import java.net.UnknownHostException

public actual fun externalHttpClient(
    publicOnly: Boolean,
    configure: HttpClientConfig<*>.() -> Unit,
): HttpClient =
    HttpClient(OkHttp) {
        if (publicOnly) engine { config { dns(PublicOnlyDns()) } }
        configure()
    }

public actual fun leadsIntoLocalNetwork(url: String): Boolean {
    // A name that does not resolve is left to the caller, which may hold what it names already.
    val found = runCatching { InetAddress.getAllByName(Url(url).host) }.getOrNull() ?: return false
    return !found.all { isPublicAddress(it.address) }
}

/** Answers only when every address of a name is public. OkHttp asks as it connects, after redirects too. */
internal class PublicOnlyDns(
    private val resolver: Dns = Dns.SYSTEM,
) : Dns {
    override fun lookup(hostname: String): List<InetAddress> {
        val found = resolver.lookup(hostname)
        // OkHttp looks up the system's HTTP proxy here too, which is usually in the local network.
        val isProxy = hostname.equals(System.getProperty("https.proxyHost"), ignoreCase = true)
        if (!isProxy && !found.all { isPublicAddress(it.address) }) {
            throw UnknownHostException("$hostname is not public")
        }
        return found
    }
}
