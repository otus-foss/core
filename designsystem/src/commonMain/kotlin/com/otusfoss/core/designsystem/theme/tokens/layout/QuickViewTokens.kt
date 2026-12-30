package com.otusfoss.core.designsystem.theme.tokens.layout

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.typography.TypeScale

/**
 * The quick view a control panel grows into when dragged down: rows of counts and faces, and the Jump to
 * row under them.
 */
public object QuickViewTokens {
    /** The gap below the panel's header row, above whatever the panel grows. */
    public val topGap: Dp = 8.dp

    /** The modules' inset, whose columns center what they hold, and the Jump to row's, whose pills start at it. */
    public val inset: Dp = 12.dp
    public val jumpInset: Dp = 20.dp

    public val moduleGap: Dp = 20.dp

    /** The Jump to row with its touch targets, which reach into the gap above its pills. */
    public val jumpHeight: Dp = Sizes.touchTarget
    public val jumpGap: Dp = moduleGap - (jumpHeight - Sizes.chipHeight) / 2

    internal val labelGap: Dp = 6.dp
    internal val labelInset: Dp = 2.dp
    internal val labelSize: TextUnit = TypeScale.label
    internal val labelLineHeight: TextUnit = 20.sp

    /** A count beside its icon, and the room its touch target has above and below. */
    internal val countSize: TextUnit = TypeScale.body
    internal val countLineHeight: TextUnit = 22.sp
    internal val countGap: Dp = 6.dp
    internal val countPadding: Dp = 6.dp

    internal val faceSize: Dp = 44.dp
    internal val fileIconSize: Dp = 22.dp

    /** The width each face takes in a scrolling row, its circle and a short name. */
    internal val faceSlot: Dp = 78.dp

    /** The sides of the "+N" pill at a scrolling row's end, and its room above and below. */
    internal val morePadding: Dp = 8.dp
    internal val moreInset: Dp = 2.dp

    /** The unread dot, the ring cut around it, and how far the dot reaches past the face's side. */
    internal val dotSize: Dp = 12.dp
    internal val dotRing: Dp = 2.dp
    internal val dotOverhang: Dp = 2.dp

    /** How far a face's count badge reaches past its side and its top. */
    internal val badgeOverhang: Dp = 6.dp
    internal val badgeRise: Dp = 4.dp

    /** A drag released faster than this, per second, settles on the next stop the way it went. */
    public val flingSpeed: Dp = 800.dp

    /** How far the panel grows before its pills have faded out. */
    public val pillsFadeDistance: Dp = 60.dp

    /** A count with nothing in it. */
    internal const val EMPTY_ALPHA: Float = 0.45f
}
