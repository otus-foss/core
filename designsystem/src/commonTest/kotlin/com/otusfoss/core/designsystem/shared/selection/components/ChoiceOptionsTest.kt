package com.otusfoss.core.designsystem.shared.selection.components

import kotlin.test.Test
import kotlin.test.assertEquals

class ChoiceOptionsTest {
    @Test
    fun theDefaultComesFirst() {
        val choices = ChoiceOptions(listOf("Day", "Device", "Year"), selected = "Year", default = "Device")
        assertEquals(listOf("Device", "Day", "Year"), choices.ordered)
    }

    @Test
    fun withoutAUsableDefaultTheOptionsKeepTheirOrder() {
        val options = listOf("Day", "Year")
        assertEquals(options, ChoiceOptions(options, selected = "Day").ordered)
        assertEquals(options, ChoiceOptions(options, selected = "Day", default = "Week").ordered)
    }
}
