package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.day.components.DayTimeline
import com.otusfoss.core.designsystem.shared.day.components.InviteDay
import com.otusfoss.core.designsystem.shared.rows.components.topHairline
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.content.InviteTokens

/**
 * An [InviteStrip] grown into the day it falls on: the same text, whose tap runs [onFold], then
 * [day] with the invite in the middle, then the same answers in the same place. The day scrolls,
 * and shows fewer hours when the card would be taller than [maxHeight].
 * Put it inside an [UnfoldingStripCard][com.otusfoss.core.designsystem.shared.rows.components.UnfoldingStripCard].
 */
@Composable
public fun InviteCard(
    content: InviteContent,
    day: InviteDay,
    onFold: () -> Unit,
    modifier: Modifier = Modifier,
    maxHeight: Dp = Dp.Infinity,
) {
    Column(modifier.fillMaxWidth().heightIn(max = maxHeight)) {
        InviteDetails(
            content,
            withFit = false,
            Modifier
                .clickable(onClickLabel = "Fold", role = Role.Button, onClick = onFold)
                .padding(bottom = InviteTokens.textTop),
            chevronUp = false,
        )
        DayTimeline(day, Modifier.weight(1f, fill = false).topHairline(OtusColors.strokeBgDark))
        Column(Modifier.topHairline(OtusColors.strokeBgDark)) { InviteFooterRow(content.footer) }
    }
}
