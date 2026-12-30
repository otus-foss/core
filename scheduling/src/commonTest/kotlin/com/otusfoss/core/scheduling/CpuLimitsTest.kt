package com.otusfoss.core.scheduling

import kotlin.test.Test
import kotlin.test.assertEquals

class CpuLimitsTest {
    @Test
    fun eachDeviceBandHasItsLimits() {
        val bands =
            mapOf(
                1..4 to CpuLimits(background = 1, model = 1),
                5..6 to CpuLimits(background = 2, model = 1),
                7..8 to CpuLimits(background = 3, model = 2),
                9..16 to CpuLimits(background = 4, model = 2),
            )
        bands.forEach { (processors, limits) ->
            processors.forEach { assertEquals(limits, CpuLimits.of(it), "$it processors") }
        }
    }
}
