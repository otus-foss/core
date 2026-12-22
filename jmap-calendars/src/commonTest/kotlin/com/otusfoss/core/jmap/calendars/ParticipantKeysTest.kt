package com.otusfoss.core.jmap.calendars

import kotlin.test.Test
import kotlin.test.assertEquals

class ParticipantKeysTest {
    private fun keys(event: String) = ParticipantKeys(parse(event))

    @Test
    fun aNewKeyIsMadeFromTheAddress() {
        assertEquals("p_mara_k_nig_studio_test", keys("{}").of("mailto:Mara.König@Studio.test"))
    }

    @Test
    fun itIsCountedOnWhileSomeoneElseHasIt() {
        val keys =
            keys(
                """{"participants": {"p_mara_cal_test": {"calendarAddress": "mailto:other@cal.test"}},
                    "recurrenceOverrides": {"2026-10-21T09:00:00": {"participants/p_mara_cal_test_2": null}}}""",
            )
        assertEquals("p_mara_cal_test_3", keys.of("mara@cal.test"))
        assertEquals("p_mara_cal_test_3", keys.of("MARA@cal.test"))
        // The same letters, another person.
        assertEquals("p_mara_cal_test_4", keys.of("mara.cal@test"))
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
}
