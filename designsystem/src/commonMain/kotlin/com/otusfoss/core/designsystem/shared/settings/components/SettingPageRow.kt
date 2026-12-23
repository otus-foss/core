package com.otusfoss.core.designsystem.shared.settings.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * A [SettingRow] that opens a page with [onOpen] and ends in a chevron. Its [description] holds
 * the page's current value or what the page holds, since a chevron row shows no value button.
 * [fadesDescription] works as on [SettingRow].
 */
@Composable
public fun SettingPageRow(
    title: String,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: DrawableResource? = null,
    fadesDescription: Boolean = false,
) {
    SettingRow(title, onOpen, modifier, description, icon, fadesDescription = fadesDescription) {
        Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true, size = SettingTokens.chevronSize)
    }
}
