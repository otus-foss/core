package com.otusfoss.core.designsystem.calendar.month.components

import com.otusfoss.core.designsystem.shared.swipe.components.DismissRule
import com.otusfoss.core.designsystem.theme.tokens.calendar.DateRoomTokens
import kotlin.math.abs
import kotlin.math.sign

/**
 * Where a released sideways swipe over a page [width] pixels wide turns: 1 to the next page, -1 to
 * the one before, 0 back to its own. [moved] and [velocity] run toward the next page. A swipe turns
 * once it went far enough, or left faster than [fling] pixels a second the way it had moved, so a
 * quick swipe back to where it began turns nothing.
 */
public fun pageTurn(
    moved: Float,
    velocity: Float,
    width: Float,
    fling: Float,
): Int {
    val side = moved.sign.toInt()
    val rule = DismissRule(width * DateRoomTokens.PAGE_FRACTION, fling)
    return if (rule.dismisses(abs(moved), velocity * side)) side else 0
}
