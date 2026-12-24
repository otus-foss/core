package com.otusfoss.core.designsystem.shared.actionbar.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.overlays.components.GrowingMenu
import com.otusfoss.core.designsystem.shared.overlays.components.MenuPopup
import com.otusfoss.core.designsystem.shared.overlays.components.MenuRows
import com.otusfoss.core.designsystem.shared.overlays.components.buttonMenuLook
import com.otusfoss.core.designsystem.shared.overlays.components.menuSurface
import com.otusfoss.core.designsystem.shared.overlays.elements.AbovePopup
import com.otusfoss.core.designsystem.shared.overlays.elements.PopupAlign
import com.otusfoss.core.designsystem.shared.pages.components.ignoreTouches
import com.otusfoss.core.designsystem.theme.tokens.overlays.ActionBarTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.MenuTokens

/**
 * Whether a bar button's menu is open. [click] runs an action, or opens its menu when it has one;
 * [Menu] draws the menu and belongs inside the button it opens from.
 */
internal class BarMenu {
    private var open by mutableStateOf(false)

    /** Runs [run], or opens [menu] when it has choices. */
    fun click(
        menu: List<UiAction>,
        run: () -> Unit = {},
    ): () -> Unit = { if (menu.isEmpty()) run() else open = true }

    /**
     * [actions] in the menu, one bar gap above the button and lined up with its [end] or start edge.
     * It grows out of the button and shrinks back into it.
     */
    @Composable
    fun Menu(
        actions: List<UiAction>,
        end: Boolean = false,
    ) = GrowingMenu(actions, open) { shown, progress ->
        val density = LocalDensity.current
        val position =
            remember(end, density) {
                with(density) {
                    AbovePopup(
                        ActionBarTokens.gap.roundToPx(),
                        MenuTokens.edge.roundToPx(),
                        if (end) PopupAlign.End else PopupAlign.Start,
                    )
                }
            }
        val close = { open = false }
        MenuPopup(position, close, focusable = open, progress, { position.origin }) {
            MenuRows(shown, close, Modifier.menuSurface(buttonMenuLook()).ignoreTouches(!open))
        }
    }
}

@Composable
internal fun rememberBarMenu(): BarMenu = remember { BarMenu() }

/**
 * Makes a bar's primary one button that runs [primary], or opens its [menu], and whose description
 * names the [context] too.
 */
@Composable
internal fun Modifier.primaryButton(
    primary: BarAction,
    context: BarContext?,
    menu: BarMenu,
    shape: Shape,
): Modifier {
    val interactions = remember { MutableInteractionSource() }
    val onClick = menu.click(primary.menu, primary.action.onClick)
    return semantics {
        contentDescription =
            listOfNotNull(
                primary.action.label,
                context?.description,
            ).joinToString(", ")
    }.clickable(
        interactions,
        indication = null,
        enabled = primary.action.enabled,
        role = Role.Button,
        onClick = onClick,
    ).controlPressFeedback(interactions, shape)
}
