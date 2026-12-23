package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_check
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.theme.colors.LocalOnSurface
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.settings.SettingTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle
import org.jetbrains.compose.resources.DrawableResource

/**
 * [rows] on one `bgRegular` card with rounded corners, a `bgLight` line between each two. A
 * [raised] group sits on a page instead of a sheet, so it takes `bgDark` with a `strokeBgDark` outline.
 */
@Composable
public fun RowGroup(
    rows: List<@Composable () -> Unit>,
    modifier: Modifier = Modifier,
    raised: Boolean = false,
) {
    val shape = SmoothCornerShape(SheetTokens.rowRadius)
    val line = if (raised) OtusColors.strokeBgDark else OtusColors.bgLight
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (raised) OtusColors.bgDark else OtusColors.bgRegular)
            .raisedOutline(raised, shape),
    ) {
        CompositionLocalProvider(LocalOnSurface provides true) {
            rows.forEachIndexed { index, row ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(Sizes.borderWidth).background(line))
                row()
            }
        }
    }
}

/**
 * A row of a [RowGroup]: an [icon] when it has one, the [label], and a `text2` [value] at its end,
 * such as a time. A check follows on the row in use, which is [checked], and a chevron on one that
 * [opens] something more.
 */
@Composable
public fun GroupRow(
    icon: DrawableResource?,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    value: String? = null,
    opens: Boolean = false,
    checked: Boolean = false,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = SheetTokens.rowHeight)
            .semantics { if (checked) selected = true }
            .clickable(role = Role.Button, onClick = onClick)
            .sheetInset(),
        horizontalArrangement = Arrangement.spacedBy(SettingTokens.rowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Symbol(icon)
        Text(label, Modifier.weight(1f), style = panelTextStyle())
        if (value != null) Text(value, style = panelTextStyle(), color = OtusColors.text2)
        if (checked) Symbol(Res.drawable.symbol_check)
        if (opens) {
            CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
                Symbol(Res.drawable.symbol_chevron_right, mirrorInRtl = true)
            }
        }
    }
}

/**
 * A row of a [RowGroup] for something saved: its [title] over [preview], the start of what it
 * holds, each on one line that fades out where it does not fit.
 */
@Composable
public fun PreviewRow(
    title: String,
    preview: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .heightIn(min = SheetTokens.previewRowHeight)
            .clickable(role = Role.Button, onClick = onClick)
            .sheetInset()
            .padding(vertical = SheetTokens.rowPadding),
        verticalArrangement = Arrangement.spacedBy(SettingTokens.textGap, Alignment.CenterVertically),
    ) {
        FadingText(
            title,
            Modifier.fillMaxWidth(),
            OtusColors.text1,
            SettingTokens.titleSize,
            lineHeight = SettingTokens.titleLineHeight,
        )
        FadingText(
            preview,
            Modifier.fillMaxWidth(),
            OtusColors.text2,
            SettingTokens.descriptionSize,
            lineHeight = SettingTokens.descriptionLineHeight,
        )
    }
}

private fun Modifier.raisedOutline(
    raised: Boolean,
    shape: Shape,
): Modifier = if (raised) strokeBorder(Sizes.borderWidth, OtusColors.strokeBgDark, shape) else this
