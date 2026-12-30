package com.otusfoss.core.designsystem.shared.sidebar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_arrow_upward
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarDetail
import com.otusfoss.core.designsystem.shared.sidebar.elements.SidebarOwl
import com.otusfoss.core.designsystem.theme.brand.AppIconStyle
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.layout.SidebarTokens

/**
 * The [Sidebar]'s footer: the [SidebarOwl] in [iconStyle] in the sidebar's bottom corner, then the
 * app's release [channel], such as "Nightly", and its [version] at the end, both in the same small
 * type and centered on the owl. When a newer build is out, pass [onUpdate]: a circled arrow then
 * leads the version, and tapping the version calls it. While the update downloads, pass its
 * [updateProgress] from 0 to 1: a ring fills around the arrow, and tapping does nothing.
 */
@Composable
public fun SidebarFooter(
    channel: String,
    version: String,
    modifier: Modifier = Modifier,
    onUpdate: (() -> Unit)? = null,
    updateProgress: Float? = null,
    iconStyle: AppIconStyle = AppIconStyle.Accent,
) {
    Row(
        modifier.fillMaxWidth().padding(start = SidebarTokens.owlStartGap, bottom = SidebarTokens.owlBottomGap),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SidebarTokens.inset),
    ) {
        SidebarOwl(Modifier.height(SidebarTokens.owlHeight), style = iconStyle)
        SidebarDetail(channel, Modifier.weight(1f))
        FooterVersion(version, onUpdate.takeIf { updateProgress == null }) {
            if (onUpdate != null || updateProgress != null) UpdateBadge(updateProgress)
        }
    }
}

@Composable
private fun FooterVersion(
    version: String,
    onUpdate: (() -> Unit)?,
    badge: @Composable () -> Unit,
) {
    Row(
        Modifier
            .heightIn(min = Sizes.touchTarget)
            .updateButton(version, onUpdate)
            .padding(horizontal = SidebarTokens.entryPadding),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SidebarTokens.inset),
    ) {
        badge()
        SidebarDetail(version)
    }
}

/** Makes the version a button that calls [onUpdate], which screen readers hear as an available update. */
@Composable
private fun Modifier.updateButton(
    version: String,
    onUpdate: (() -> Unit)?,
): Modifier {
    if (onUpdate == null) return this
    val interactions = remember { MutableInteractionSource() }
    val shape = SmoothCornerShape(SidebarTokens.entryRadius)
    return semantics { contentDescription = "Update available, $version installed" }
        .clickable(interactions, indication = null, onClickLabel = "Get the update", onClick = onUpdate)
        .clip(shape)
        .controlPressFeedback(interactions, shape)
}

/**
 * The `bgLight` circle, the fill of controls, with a `text2` arrow, the version's color,
 * ringed in `accentLight` by the download's [progress] while there is one.
 */
@Composable
private fun UpdateBadge(progress: Float?) {
    val ring = OtusColors.accentLight
    Box(
        Modifier
            .size(SidebarTokens.updateBadge)
            .progressRing(progress, ring)
            .background(OtusColors.bgLight, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides OtusColors.text2) {
            Symbol(Res.drawable.symbol_arrow_upward, size = SidebarTokens.updateIcon)
        }
    }
}

/** A [color] ring that fills clockwise from the top as [progress] goes from 0 to 1. */
private fun Modifier.progressRing(
    progress: Float?,
    color: Color,
): Modifier =
    if (progress == null) {
        this
    } else {
        semantics { progressBarRangeInfo = ProgressBarRangeInfo(progress, 0f..1f) }
            .drawWithContent {
                drawContent()
                val width = SidebarTokens.updateRing.toPx()
                drawArc(
                    color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = Offset(width / 2, width / 2),
                    size = Size(size.width - width, size.height - width),
                    style = Stroke(width, cap = StrokeCap.Round),
                )
            }
    }
