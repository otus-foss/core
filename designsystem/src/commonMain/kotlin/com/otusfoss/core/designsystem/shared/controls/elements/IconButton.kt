package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes

/**
 * A round button around a symbol. A [badgeCount] above zero puts a small count on its top end, such as
 * the number of active filters on the filter button; the badge sits outside the circle's clip, so it
 * is never cut off. [look] sets what is behind the symbol.
 */
@Composable
public fun IconButton(
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    look: IconButtonLook = IconButtonLook.Filled,
    badgeCount: Int = 0,
    content: @Composable () -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(Sizes.touchTarget)
            .semantics { contentDescription = description }
            .clickable(interactions, indication = null, enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.size(Sizes.chipHeight)) {
            Box(
                Modifier
                    .matchParentSize()
                    .reportControlVisualBounds()
                    .controlPressFeedback(interactions)
                    .then(look.fill())
                    .clip(CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides if (enabled) OtusColors.text1 else OtusColors.text3,
                    LocalContentAlpha provides 1f,
                    LocalSymbolSize provides
                        if (look == IconButtonLook.Filled) ControlTokens.chipIconSize else LocalSymbolSize.current,
                ) { content() }
            }
            if (badgeCount > 0) {
                CountBadge(
                    badgeCount.toString(),
                    Modifier
                        .align(Alignment.TopEnd)
                        .offset(ControlTokens.badgeOverhang, -ControlTokens.badgeOverhang),
                )
            }
        }
    }
}

/** What is behind an [IconButton]'s symbol. */
public enum class IconButtonLook {
    /** A circle one step up from what the button lies on, like the chips beside it, the default. */
    Filled,

    /** A `bgDark` circle, such as in a panel's header. */
    Plain,

    /** Nothing, for a field or row that has its own fill. */
    Bare,
}

@Composable
private fun IconButtonLook.fill(): Modifier =
    when (this) {
        IconButtonLook.Filled -> Modifier.controlSurface(CircleShape)
        IconButtonLook.Plain -> Modifier.background(OtusColors.bgDark, CircleShape)
        IconButtonLook.Bare -> Modifier
    }
