package com.otusfoss.core.designsystem.shared.controls.components

import kotlin.test.Test
import kotlin.test.assertEquals

class PairPrimaryWidthTest {
    @Test
    fun shortLabelsShareTheWidth() = assertEquals(500, pairPrimaryWidth(1000, 200, 300))

    @Test
    fun aLongPrimaryLabelWidensUntilItFits() = assertEquals(700, pairPrimaryWidth(1000, 200, 700))

    @Test
    fun aLongSecondaryLabelNarrowsThePrimary() = assertEquals(350, pairPrimaryWidth(1000, 650, 300))

    @Test
    fun whenBothCannotFitAShortSecondaryKeepsOneLine() = assertEquals(800, pairPrimaryWidth(1000, 200, 900))

    @Test
    fun whenBothCannotFitAShortPrimaryKeepsOneLine() = assertEquals(300, pairPrimaryWidth(1000, 900, 300))

    @Test
    fun twoLongLabelsWrapInEqualHalves() = assertEquals(500, pairPrimaryWidth(1000, 600, 900))
}
