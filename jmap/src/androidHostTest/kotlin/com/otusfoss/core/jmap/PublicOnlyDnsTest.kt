package com.otusfoss.core.jmap

import okhttp3.Dns
import java.net.InetAddress
import java.net.UnknownHostException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PublicOnlyDnsTest {
    @Test
    fun aPublicNameWithAnAddressInTheHomeNetworkIsNotConnectedTo() {
        for (answer in listOf(listOf("192.168.1.1"), listOf("93.184.216.34", "127.0.0.1"), listOf("fd00::1"))) {
            val dns = PublicOnlyDns(resolving(answer))
            assertFailsWith<UnknownHostException>(answer.toString()) { dns.lookup("icons.example.net") }
        }
    }

    @Test
    fun aPublicNameWithPublicAddressesKeepsThem() {
        val answer = listOf("93.184.216.34", "2606:4700::1111")
        assertEquals(2, PublicOnlyDns(resolving(answer)).lookup("shop.com").size)
    }

    @Test
    fun anAddressInTheUrlItselfIsChecked() {
        assertTrue(leadsIntoLocalNetwork("https://192.168.1.1/status.png"))
        assertTrue(leadsIntoLocalNetwork("http://[::1]:8080/"))
        assertFalse(leadsIntoLocalNetwork("https://93.184.216.34/logo.png"))
    }

    private fun resolving(addresses: List<String>) =
        object : Dns {
            override fun lookup(hostname: String): List<InetAddress> = addresses.map(InetAddress::getByName)
        }
}
