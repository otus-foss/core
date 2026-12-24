package com.otusfoss.core.jmap.calendars

import kotlin.test.Test
import kotlin.test.assertEquals

class ParticipantKeysTest {
    private fun keys(event: String) = ParticipantKeys(parse(event))

    @Test
    fun aNewKeyIsMadeFromTheAddress() {
        assertEquals("p_mara_2e_k_f6_nig_40_studio_2e_test", keys("{}").of("mailto:Mara.König@Studio.test"))
    }

    @Test
    fun itIsCountedOnWhileSomeoneElseHasIt() {
        val keys =
            keys(
                """{"participants": {"p_mara_40_cal_2e_test": {"calendarAddress": "mailto:other@cal.test"}},
                    "recurrenceOverrides": {"2026-10-21T09:00:00": {"participants/p_mara_40_cal_2e_test_2": null}}}""",
            )
        assertEquals("p_mara_40_cal_2e_test_3", keys.of("mara@cal.test"))
        assertEquals("p_mara_40_cal_2e_test_3", keys.of("MARA@cal.test"))
    }

    @Test
    fun someoneWithOneKeyOnEveryDateKeepsIt() {
        val keys =
            keys(
                """{"participants": {"a": {"calendarAddress": "mailto:eli@cal.test"}},
                    "recurrenceOverrides": {"2026-10-21T09:00:00":
                      {"participants/p1": {"calendarAddress": "mailto:mara@cal.test"}}}}""",
            )
        assertEquals(listOf("a", "p1"), listOf(keys.of("eli@cal.test"), keys.of("mara@cal.test")))
    }

    @Test
    fun aKeyIsNoLongerThanAnIdMayBe() {
        val long = "a".repeat(300) + "@cal.test"
        val taken = "p_" + "a".repeat(253)
        val keys = keys("""{"participants": {"$taken": {"calendarAddress": "mailto:other@cal.test"}}}""")
        assertEquals("p_" + "a".repeat(251) + "_2", keys.of(long))
    }

    // Each device knows only its own copy, so nothing but the address can keep the keys apart.
    @Test
    fun twoDevicesNeverGiveTwoAddressesOneKey() {
        val event = """{"participants": {"o": {"calendarAddress": "mailto:mara@cal.test"}}}"""
        val addresses = listOf("alex.lee@cal.test", "alex-lee@cal.test", "alex_lee@cal.test", "alex@lee.cal.test")
        assertEquals(addresses.size, addresses.map { keys(event).of(it) }.toSet().size)
    }
}
