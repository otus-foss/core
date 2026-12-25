package com.otusfoss.core.designsystem.shared.people.components

/** A circle around ([x], [y]), measured from the middle of the first one that [packCircles] placed. */
internal data class PackedCircle(
    val x: Float,
    val y: Float,
    val radius: Float,
)
