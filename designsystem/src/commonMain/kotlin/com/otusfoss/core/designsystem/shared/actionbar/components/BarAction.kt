package com.otusfoss.core.designsystem.shared.actionbar.components

import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import org.jetbrains.compose.resources.DrawableResource

/**
 * One [action] in an [ActionBar]. A secondary action shows only its symbol, and names itself with
 * its label to accessibility services and in a long-press tooltip; one without a symbol shows its
 * label as a word in the group, such as an answer to an invitation. The primary needs a symbol and
 * shows its label when the bar has no context. A disabled action keeps its place. An action
 * with a [menu] opens it in a [ContextMenu][com.otusfoss.core.designsystem.shared.overlays.components.ContextMenu]
 * above the button instead of running its own click. A choice says whether it is [on], such as the
 * answer already given; null means the action is none. A word shows it with a `selectedFill` behind
 * it, and accessibility services read it as selected.
 */
public class BarAction(
    public val action: UiAction,
    public val menu: List<UiAction> = emptyList(),
    public val on: Boolean? = null,
) {
    internal val symbol: DrawableResource? = action.symbol
}

/** The two lines of a shell: the bold [title] and the small [subtitle] under it. */
public class BarWords(
    public val title: String,
    public val subtitle: String,
)

/**
 * What the primary action applies to, shown in the shell beside it: a [token] at the start, and a
 * [subtitle] as the small line under the primary's label, such as "5 people" under "Reply all".
 * Accessibility services read [description] after the label; pass it when the subtitle leaves out
 * what the token shows, such as a date. Where the primary's label is too long for its line, the shell
 * shows [whenTight] instead, such as "Send invites" over "Move to 10:15".
 *
 * Non-empty [choices] make the context its own button, which opens
 * them in a [ContextMenu][com.otusfoss.core.designsystem.shared.overlays.components.ContextMenu] above the
 * shell, such as other address books to save to, while the action keeps running the primary.
 *
 * A subtitle that does not fit fades at its end, or at its start with [keepsEnd], for one whose end
 * tells the most, such as an email address with its domain.
 */
public class BarContext(
    public val subtitle: String,
    public val token: BarToken,
    public val description: String = subtitle,
    public val choices: List<UiAction> = emptyList(),
    public val whenTight: BarWords? = null,
    public val keepsEnd: Boolean = false,
)
