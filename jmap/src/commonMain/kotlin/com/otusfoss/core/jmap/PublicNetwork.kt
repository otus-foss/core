package com.otusfoss.core.jmap

import io.ktor.client.HttpClient
import io.ktor.client.HttpClientConfig

/**
 * The platform's plain HTTP client, for requests to hosts that a stranger may have named. With
 * [publicOnly], it refuses as it connects a name that resolves outside the public internet, where
 * the platform can check, which is on Android.
 */
public expect fun externalHttpClient(
    publicOnly: Boolean,
    configure: HttpClientConfig<*>.() -> Unit,
): HttpClient

/**
 * Whether [url] names a host in a local network, for a view that loads it by itself. It may resolve
 * the name, so call it off the main thread. Always false where the platform cannot check.
 */
public expect fun leadsIntoLocalNetwork(url: String): Boolean

/**
 * Whether the IP [address], four or sixteen bytes, is on the public internet: not private, loopback,
 * link-local, unique local, carrier-grade NAT, multicast or unspecified, also as IPv4 inside IPv6.
 */
internal fun isPublicAddress(address: ByteArray): Boolean =
    when {
        address.size == IPV4_BYTES -> {
            isPublicIpv4(address)
        }

        // IPv4 written as IPv6: mapped, or reached through a NAT64 gateway.
        address.startsWith(MAPPED_PREFIX) || address.startsWith(NAT64_PREFIX) -> {
            isPublicIpv4(address.copyOfRange(MAPPED_PREFIX.size, address.size))
        }

        // 6to4 carries its IPv4 address after the prefix.
        address.startsWith(SIX_TO_FOUR_PREFIX) -> {
            isPublicIpv4(address.copyOfRange(SIX_TO_FOUR_PREFIX.size, SIX_TO_FOUR_PREFIX.size + IPV4_BYTES))
        }

        // Only 2000::/3 is global unicast.
        else -> {
            address[0].toInt() and GLOBAL_UNICAST_MASK == GLOBAL_UNICAST
        }
    }

private fun isPublicIpv4(address: ByteArray): Boolean {
    val value = address.asInt()
    return LOCAL_IPV4_BLOCKS.none { (start, bits) -> (value xor start) ushr (Int.SIZE_BITS - bits) == 0 }
}

private fun ByteArray.asInt(): Int = fold(0) { value, byte -> (value shl Byte.SIZE_BITS) or byte.toUByte().toInt() }

private fun ByteArray.startsWith(prefix: ByteArray): Boolean = prefix.indices.all { this[it] == prefix[it] }

/** This network, private, carrier-grade NAT, loopback, link-local, and multicast with what follows it. */
private val LOCAL_IPV4_BLOCKS =
    listOf(
        "0.0.0.0/8",
        "10.0.0.0/8",
        "100.64.0.0/10",
        "127.0.0.0/8",
        "169.254.0.0/16",
        "172.16.0.0/12",
        "192.168.0.0/16",
        "224.0.0.0/3",
    ).map { block ->
        val start = block.substringBefore('/').split('.').map { it.toInt().toByte() }
        start.toByteArray().asInt() to block.substringAfter('/').toInt()
    }

private const val IPV4_BYTES = 4
private const val GLOBAL_UNICAST_MASK = 0xE0
private const val GLOBAL_UNICAST = 0x20
private val MAPPED_PREFIX = "00000000000000000000ffff".hexToByteArray()
private val NAT64_PREFIX = "0064ff9b0000000000000000".hexToByteArray()
private val SIX_TO_FOUR_PREFIX = "2002".hexToByteArray()
