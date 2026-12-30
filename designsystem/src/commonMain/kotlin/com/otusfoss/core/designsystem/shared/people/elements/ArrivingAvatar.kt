package com.otusfoss.core.designsystem.shared.people.elements

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.theme.motion.motionTween

/**
 * An [Avatar] whose [image] comes later than the rest, such as from the network: it shows [initial] until
 * then, and the picture fades in over it. An image that is there from the start shows at once.
 */
@Composable
public fun ArrivingAvatar(
    initial: String,
    image: ImageBitmap?,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val shown = remember { Animatable(if (image == null) 0f else 1f) }
    // A picture can be transparent in places, so nothing stays behind one that has arrived.
    val arrived by remember { derivedStateOf { shown.value == 1f } }
    val fade = motionTween<Float>()
    LaunchedEffect(image != null) { shown.animateTo(if (image == null) 0f else 1f, fade) }
    Box(modifier) {
        Avatar(if (arrived) "" else initial, size = size)
        if (image != null) {
            AvatarPhoto(image, Modifier.matchParentSize().clip(CircleShape).graphicsLayer { alpha = shown.value })
        }
    }
}
