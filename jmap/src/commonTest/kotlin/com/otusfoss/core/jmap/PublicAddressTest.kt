package com.otusfoss.core.jmap

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PublicAddressTest {
    @Test
    fun addressesOfALocalNetworkAreNotPublic() {
        listOf(
            v4(0, 0, 0, 0),
            v4(10, 1, 2, 3),
            v4(100, 64, 0, 1),
            v4(127, 0, 0, 1),
            v4(169, 254, 1, 1),
            v4(172, 16, 0, 1),
            v4(172, 31, 255, 255),
            v4(192, 168, 1, 1),
            v4(224, 0, 0, 251),
            v4(255, 255, 255, 255),
            v6(0),
            v6(0, 0, 0, 0, 0, 0, 0, 1),
            v6(0xfe80),
            v6(0xfec0),
            v6(0xfd00, 0x1234),
            v6(0xff02),
            v6(0, 0, 0, 0, 0, 0xffff, 0xc0a8, 0x0101),
            v6(0x64, 0xff9b, 0, 0, 0, 0, 0x0a00, 0x0001),
            v6(0x64, 0xff9b, 1, 0, 0, 0, 0x5db8, 0xd822),
            v6(0x2002, 0x7f00, 0x0001),
        ).forEach { assertFalse(isPublicAddress(it), it.joinToString(".")) }
    }

    @Test
    fun addressesOfThePublicInternetStayPublicAlsoBehindNat64() {
        listOf(
            v4(93, 184, 216, 34),
            v4(100, 63, 0, 1),
            v4(100, 128, 0, 1),
            v4(172, 32, 0, 1),
            v4(192, 169, 0, 1),
            v6(0x2606, 0x4700, 0, 0, 0, 0, 0, 0x1111),
            v6(0, 0, 0, 0, 0, 0xffff, 0x5db8, 0xd822),
            v6(0x64, 0xff9b, 0, 0, 0, 0, 0x5db8, 0xd822),
            v6(0x2002, 0x5db8, 0xd822),
        ).forEach { assertTrue(isPublicAddress(it), it.joinToString(".")) }
    }

    private fun v4(vararg parts: Int): ByteArray = ByteArray(parts.size) { parts[it].toByte() }

    /** The sixteen bytes of an IPv6 address from its leading groups; the rest are zero. */
    private fun v6(vararg groups: Int): ByteArray =
        ByteArray(16) { index ->
            val group = groups.getOrElse(index / 2) { 0 }
            (if (index % 2 == 0) group shr 8 else group).toByte()
        }
}
