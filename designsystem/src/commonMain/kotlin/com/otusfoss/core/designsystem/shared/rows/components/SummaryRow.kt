package com.otusfoss.core.designsystem.shared.rows.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.overlays.elements.sheetInset
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.shared.people.components.SmallAvatar
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.overlays.SheetTokens
import com.otusfoss.core.designsystem.theme.tokens.people.SummaryTokens

/**
 * What a sheet acts on, such as the message being moved: [leading], often an avatar, beside
 * [title] over a `text2` [subtitle], one line each, flat on the sheet. A line that does not fit
 * fades out. It only shows them, so screen readers read it as one item.
 */
@Composable
public fun SummaryRow(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    leading: @Composable () -> Unit = {},
) {
    SummaryRowFrame(title, modifier, leading) { SummaryText(subtitle, Modifier) }
}

/**
 * A [SummaryRow] whose second line names [people], such as the senders of several messages,
 * each after a small avatar. Up to three are named; the rest are counted as "+N". Long names
 * shorten so every named person keeps a share of the line.
 */
@Composable
public fun SummaryRow(
    title: String,
    people: List<NamedAvatar>,
    modifier: Modifier = Modifier,
) {
    SummaryRowFrame(title, modifier, leading = {}) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(SummaryTokens.personGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            people.take(SummaryTokens.PEOPLE_LIMIT).forEach { person ->
                SummaryPerson(person, Modifier.weight(1f, fill = false))
            }
            val hidden = people.size - SummaryTokens.PEOPLE_LIMIT
            if (hidden > 0) SummaryText("+$hidden", Modifier)
        }
    }
}

@Composable
private fun SummaryRowFrame(
    title: String,
    modifier: Modifier,
    leading: @Composable () -> Unit,
    subtitle: @Composable () -> Unit,
) {
    Row(
        modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {}
            .sheetInset(),
        horizontalArrangement = Arrangement.spacedBy(SummaryTokens.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leading()
        Column(Modifier.weight(1f)) {
            FadingText(title, Modifier, OtusColors.text1)
            subtitle()
        }
    }
}

@Composable
private fun SummaryText(
    text: String,
    modifier: Modifier,
) {
    FadingText(text, modifier, OtusColors.text2, SheetTokens.detailSize)
}

@Composable
private fun SummaryPerson(
    person: NamedAvatar,
    modifier: Modifier,
) {
    Row(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(SummaryTokens.avatarGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SmallAvatar(person.avatar)
        SummaryText(person.name, Modifier.weight(1f, fill = false))
    }
}
