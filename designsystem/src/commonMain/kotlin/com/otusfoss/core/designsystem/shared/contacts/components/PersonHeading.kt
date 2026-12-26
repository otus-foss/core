package com.otusfoss.core.designsystem.shared.contacts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.ExpandingAvatar
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.people.AvatarTokens
import com.otusfoss.core.designsystem.theme.tokens.people.ContactTokens
import com.otusfoss.core.designsystem.theme.typography.TypeScale
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The top of a person's sheet: a large [avatar], whose photo opens on a tap, over the [name] and the
 * [address], which is null while it is all there is to name them by. Both wrap, since the address is
 * what tells two people with one name apart. It names the sheet, so the sheet's header shows no
 * title. The [actions] share the row below, the first in accent.
 */
@Composable
public fun PersonHeading(
    avatar: ChipAvatar,
    name: String,
    address: String?,
    actions: List<UiAction>,
    modifier: Modifier = Modifier,
) {
    PersonHeading(name, address, actions, modifier) { ExpandingAvatar(avatar, AvatarTokens.sheetSize) }
}

/**
 * The same heading around an [avatar] of the caller's own at [AvatarTokens.sheetSize], such as one whose
 * picture is still on its way, with any [detail] under the [name].
 */
@Composable
public fun PersonHeading(
    name: String,
    detail: String?,
    actions: List<UiAction>,
    modifier: Modifier = Modifier,
    avatar: @Composable () -> Unit,
) {
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        avatar()
        Spacer(Modifier.height(ContactTokens.sheetAvatarGap))
        Text(
            name,
            Modifier.padding(horizontal = SheetTokens.inset).semantics { heading() },
            color = OtusColors.text1,
            fontSize = TypeScale.name,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            lineHeight = TypeScale.nameLineHeight,
            style = panelTextStyle(),
        )
        if (detail != null) Detail(detail)
        Spacer(Modifier.height(ContactTokens.sheetPersonBottom))
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = PageTokens.pageInset)
                .padding(bottom = ContactTokens.sheetActionsBottom),
            horizontalArrangement = Arrangement.spacedBy(ControlTokens.pairGap),
        ) {
            actions.forEachIndexed { index, action ->
                ActionButton(
                    action.label,
                    action.onClick,
                    Modifier.weight(1f),
                    primary = index == 0,
                    enabled = action.enabled,
                    icon = action.symbol,
                )
            }
        }
    }
}

@Composable
private fun Detail(detail: String) {
    Text(
        detail,
        Modifier.padding(top = ContactTokens.sheetNameGap).padding(horizontal = SheetTokens.inset),
        color = OtusColors.text2,
        fontSize = SheetTokens.detailSize,
        textAlign = TextAlign.Center,
        style = panelTextStyle(),
    )
}
