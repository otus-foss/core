package com.otusfoss.core.designsystem.mail.inbox.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_calendar_add_on
import com.otusfoss.core.designsystem.resources.symbol_edit
import com.otusfoss.core.designsystem.resources.symbol_filter_list
import com.otusfoss.core.designsystem.resources.symbol_mark_email_read
import com.otusfoss.core.designsystem.resources.symbol_person
import com.otusfoss.core.designsystem.resources.symbol_search
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.people.elements.initialsSize
import com.otusfoss.core.designsystem.shared.settings.components.PhoneExpansion
import com.otusfoss.core.designsystem.shared.settings.components.growingRows
import com.otusfoss.core.designsystem.theme.colors.OtusPalette
import com.otusfoss.core.designsystem.theme.shapes.SmoothCornerShape
import com.otusfoss.core.designsystem.theme.shapes.strokeBorder
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.settings.ThemeTokens
import org.jetbrains.compose.resources.DrawableResource

/**
 * The inbox a theme preview's phone shows, drawn in [palette]: filter pills, message rows, of which
 * [expansion] shows more as the phone grows, and the action bar.
 */
@Composable
public fun ColumnScope.InboxPhoneScreen(
    palette: OtusPalette,
    expansion: PhoneExpansion,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.inlineGap)) {
        SketchPill("People", Res.drawable.symbol_person, palette, selected = true)
        SketchPill("Date", Res.drawable.symbol_calendar_add_on, palette, selected = false)
    }
    Column(Modifier.growingRows(expansion, shown = SHRUNK_ROWS, total = sampleMessages.size)) {
        sampleMessages.forEachIndexed { index, message -> SketchMessage(message, palette, selected = index == 0) }
    }
    SketchBar(palette)
}

/** The search field of the inbox's control panel, as the grown phone shows it. */
@Composable
public fun InboxPhonePanel(palette: OtusPalette) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(ThemeTokens.previewBarHeight)
            .background(palette.bgRegular, CircleShape)
            .padding(horizontal = ThemeTokens.previewBarPadding),
        horizontalArrangement = Arrangement.spacedBy(ThemeTokens.previewIconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Symbol(Res.drawable.symbol_search, size = ThemeTokens.previewIcon)
        Text("Search inbox", Modifier.weight(1f), color = palette.text2, fontSize = ThemeTokens.previewSubjectSize)
        Box(Modifier.size(ThemeTokens.previewIcon).background(palette.accentRegular, CircleShape))
    }
}

private const val SHRUNK_ROWS = 3

@Composable
private fun SketchPill(
    label: String,
    icon: DrawableResource,
    palette: OtusPalette,
    selected: Boolean,
) {
    Row(
        Modifier
            .height(ThemeTokens.customPillHeight)
            .background(if (selected) palette.selectedFill else palette.bgRegular, CircleShape)
            .strokeBorder(Sizes.borderWidth, palette.strokeBgDark, CircleShape)
            .padding(horizontal = ThemeTokens.customPillPadding),
        horizontalArrangement = Arrangement.spacedBy(ThemeTokens.previewIconGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Symbol(icon, size = ThemeTokens.previewIcon)
        Text(label, fontSize = ThemeTokens.previewSubjectSize)
    }
}

private class SampleMessage(
    val initials: String,
    val from: String,
    val time: String,
    val subject: String,
)

private val sampleMessages =
    listOf(
        SampleMessage("GH", "Grace Hopper", "10:42", "Q4 launch plan"),
        SampleMessage("AB", "Acme Billing", "09:15", "Invoice 1042 for September"),
        SampleMessage("MK", "Mara König", "Sat", "Notes from Thursday"),
        SampleMessage("LT", "Linus Torvalds", "Fri", "Re: patch review"),
        SampleMessage("TR", "Travel desk", "Fri", "Your trip to Lisbon"),
        SampleMessage("AL", "Ada Lovelace", "Thu", "Notes on the engine"),
        SampleMessage("NS", "Newsletter", "Wed", "This week in design"),
        SampleMessage("KJ", "Katherine Johnson", "Tue", "Orbit numbers"),
        SampleMessage("PB", "Parcel service", "Mon", "Your parcel is on its way"),
        SampleMessage("RF", "Rosalind Franklin", "Oct 30", "Photo 51"),
    )

@Composable
private fun SketchMessage(
    message: SampleMessage,
    palette: OtusPalette,
    selected: Boolean,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(
                if (selected) palette.selectedFill else palette.bgRegular,
                SmoothCornerShape(ThemeTokens.previewRowRadius),
            ).padding(ThemeTokens.previewRowPadding),
        horizontalArrangement = Arrangement.spacedBy(ThemeTokens.previewRowGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(ThemeTokens.previewAvatar).background(palette.bgDark, CircleShape), Alignment.Center) {
            val avatar = ThemeTokens.previewAvatar
            val size = with(LocalDensity.current) { initialsSize(ThemeTokens.previewDetailSize, avatar) }
            Text(message.initials, fontSize = size)
        }
        Column(Modifier.weight(1f)) {
            Row {
                val detail = if (selected) palette.text1 else palette.text2
                Text(message.from, Modifier.weight(1f), color = detail, fontSize = ThemeTokens.previewDetailSize)
                Text(message.time, color = detail, fontSize = ThemeTokens.previewDetailSize)
            }
            Text(
                message.subject,
                fontSize = ThemeTokens.previewSubjectSize,
                lineHeight = ThemeTokens.previewSubjectLineHeight,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** The action bar: a group of three actions beside the accent New mail button. */
@Composable
private fun SketchBar(palette: OtusPalette) {
    Row(
        Modifier.fillMaxWidth().height(ThemeTokens.previewBarHeight),
        horizontalArrangement = Arrangement.spacedBy(Spacing.inlineGap),
    ) {
        Row(
            Modifier
                .fillMaxHeight()
                .background(palette.bgDark, CircleShape)
                .strokeBorder(Sizes.borderWidth, palette.surfaceEdge, CircleShape)
                .padding(horizontal = ThemeTokens.previewBarPadding),
            horizontalArrangement = Arrangement.spacedBy(ThemeTokens.previewBarPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            listOf(Res.drawable.symbol_search, Res.drawable.symbol_filter_list, Res.drawable.symbol_mark_email_read)
                .forEach { Symbol(it, size = ThemeTokens.previewIcon) }
        }
        Row(
            Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(palette.accentDark, CircleShape)
                .padding(horizontal = ThemeTokens.previewBarPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "New mail",
                Modifier.weight(1f),
                color = palette.onAccent,
                fontSize = ThemeTokens.previewSubjectSize,
                fontWeight = FontWeight.SemiBold,
            )
            CompositionLocalProvider(LocalContentColor provides palette.onAccent) {
                Symbol(Res.drawable.symbol_edit, size = ThemeTokens.previewIcon)
            }
        }
    }
}
