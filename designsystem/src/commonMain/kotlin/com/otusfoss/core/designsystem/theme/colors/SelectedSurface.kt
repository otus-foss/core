package com.otusfoss.core.designsystem.theme.colors

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.otusfoss.core.designsystem.theme.motion.MotionSpeed
import com.otusfoss.core.designsystem.theme.motion.motionTween

/**
 * Whether the content sits on `selectedFill`, such as inside a selected card or chip, or a primary button
 * that waits. Quiet outlines, switch tracks, and avatars are drawn in that same grey, so there they
 * take a color that shows.
 */
public val LocalOnSelectedFill: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }

/**
 * The gray of a small part on any surface, such as an avatar or a count: `bgLight`, or the page's
 * color where [LocalOnSelectedFill] says it sits on that same gray, such as in a chip or a selected
 * row. It eases between the two as a row becomes selected.
 */
@Composable
internal fun quietFill(): Color {
    val onGray by animateFloatAsState(if (LocalOnSelectedFill.current) 1f else 0f, motionTween(MotionSpeed.Fast))
    return lerp(OtusColors.bgLight, OtusColors.bgRegular, onGray)
}

/**
 * Whether the content sits on a `bgDark` surface, such as a sheet, a dialog, a grown panel, or a raised
 * card, and not on the page. Value buttons and text fields are `bgDark` on a page, so on a surface they
 * take `bgLight`.
 */
internal val LocalOnSurface: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }

/**
 * Whether the content sits on the accent, such as in a chip that is on. A part that is the accent
 * elsewhere, such as an unread count, swaps its two colors there.
 */
internal val LocalOnAccent: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }
