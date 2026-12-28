package com.otusfoss.core.designsystem.shared.people.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.people.AvatarTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * [avatar] with [badge] on its bottom-right edge. The badge sits outside the avatar's clip, so it
 * can overhang it.
 */
@Composable
public fun BadgedAvatar(
    badge: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
    avatar: @Composable () -> Unit,
) {
    Box(modifier) {
        avatar()
        if (badge != null) {
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(-AvatarTokens.badgeOffset, -AvatarTokens.badgeOffset),
            ) { badge() }
        }
    }
}

/**
 * A small avatar for a [BadgedAvatar]'s badge, such as the account a mail arrived in. A ring in the
 * color of the page, or of a sheet or panel under [LocalOnSurface], cuts it out of the avatar
 * under it, and its `bgDark` fill sets it apart from that avatar. It has room for the first of its
 * [initials]. It is decoration: the row's description names the account.
 */
@Composable
internal fun AvatarBadge(
    initials: String,
    modifier: Modifier = Modifier,
    image: ImageBitmap? = null,
    fill: Color = OtusColors.bgDark,
    symbol: DrawableResource? = null,
    content: Color = OtusColors.text2,
) {
    Box(
        modifier
            .size(AvatarTokens.badgeSize)
            .background(if (LocalOnSurface.current) OtusColors.bgDark else OtusColors.bgRegular, CircleShape)
            .padding(AvatarTokens.badgeRing)
            .border(Sizes.borderWidth, OtusColors.surfaceEdge, CircleShape)
            .padding(Sizes.borderWidth)
            .clip(CircleShape)
            .background(fill),
        contentAlignment = Alignment.Center,
    ) {
        when {
            image != null -> AvatarPhoto(image, Modifier.matchParentSize())
            symbol != null -> AvatarSymbol(symbol, AvatarTokens.badgeSize, content)
            else -> BadgeInitial(initials.firstCharacter(), content)
        }
    }
}

/** The first character, with both halves of one that takes two, such as an emoji. */
private fun String.firstCharacter(): String = take(if (firstOrNull()?.isHighSurrogate() == true) 2 else 1)

@Composable
private fun BadgeInitial(
    initial: String,
    color: Color,
) {
    // It fills the badge at the default text size, so it has no room to grow.
    val size =
        with(LocalDensity.current) {
            AvatarTokens.badgeInitialsSize.value.dp
                .toSp()
        }
    Text(
        initial,
        color = color,
        fontSize = size,
        lineHeight = size,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
    )
}
