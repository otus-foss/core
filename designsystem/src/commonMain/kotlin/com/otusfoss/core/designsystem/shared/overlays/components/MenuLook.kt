package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.theme.LocalMenuDim
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.raisedSurface
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.MenuTokens

/** What a menu's surface looks like, by what opened it and what it lies on. */
internal enum class MenuLook {
    /** The menu of a button or a preview, over the dimmed app: the raised `bgDark`, without an outline. */
    Raised,

    /** The menu of a held row or element: the controls' `bgLight`, without an outline. */
    Held,

    /** A menu in a sheet, or a dropdown, with no dim behind it to set it apart: `bgDark` with a `bgLight` outline. */
    Outlined,
}

/** The look of a button's menu, which has no dim behind it in a sheet, whose color is its own. */
@Composable
internal fun buttonMenuLook(): MenuLook = if (LocalMenuDim.current == null) MenuLook.Outlined else MenuLook.Raised

/** The surface that every menu sits on. */
internal fun Modifier.menuSurface(look: MenuLook): Modifier {
    val shape = SmoothCornerShape(MenuTokens.radius)
    return when (look) {
        MenuLook.Raised -> {
            raisedSurface(shape)
        }

        MenuLook.Held -> {
            background(OtusColors.bgLight, shape)
        }

        MenuLook.Outlined -> {
            background(OtusColors.bgDark, shape).strokeBorder(Sizes.borderWidth, OtusColors.bgLight, shape)
        }
    }
}
