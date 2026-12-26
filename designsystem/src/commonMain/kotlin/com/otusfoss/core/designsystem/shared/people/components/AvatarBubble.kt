package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.ui.graphics.ImageBitmap

/**
 * One face of [AvatarBubbles], as large as its [weight], such as a number of contributions, asks for.
 * It shows [initials] until its [image] arrives, and screen readers hear [label].
 */
public class AvatarBubble(
    public val label: String,
    public val initials: String,
    public val weight: Int,
    public val image: ImageBitmap?,
    public val onClick: () -> Unit,
)
