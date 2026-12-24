package com.otusfoss.core.designsystem.mail.folders.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.elements.ChipFrame
import com.otusfoss.core.designsystem.shared.controls.elements.ChipLayout
import com.otusfoss.core.designsystem.shared.controls.elements.ChipRole
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.controlSurface
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.tokens.selection.RuleChipTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * One condition or action of a rule in the rule editor, as a pill that opens it: "Subject contains"
 * dim, then the value. A sentence too long for the row fades out at its end.
 */
@Composable
public fun RuleChip(
    line: RuleChipLine,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ChipFrame(
        onClick,
        modifier,
        selected = null,
        enabled = true,
        role = ChipRole.Button,
        layout = ChipLayout(start = ControlTokens.chipEnd),
    ) {
        FadingText(line.sentence(), Modifier.weight(1f, fill = false), panelTextStyle())
    }
}

/** A rule in one small dim pill that only shows it, such as under a folder's name. */
@Composable
public fun RuleTag(
    line: RuleChipLine,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .controlSurface(CircleShape)
            .heightIn(min = RuleChipTokens.tagHeight)
            .padding(horizontal = RuleChipTokens.tagPadding),
        contentAlignment = Alignment.Center,
    ) {
        FadingText(
            line.text,
            Modifier,
            OtusColors.text2,
            SettingTokens.descriptionSize,
            lineHeight = SettingTokens.descriptionLineHeight,
            style = LocalTextStyle.current,
        )
    }
}
