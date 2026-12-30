package com.otusfoss.core.designsystem.shared.controls.elements

import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens

/** The small `text2` chevron at the end of a row that opens a page or a sheet. */
@Composable
internal fun RowChevron() {
    CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
        Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true, size = SettingTokens.chevronSize)
    }
}
