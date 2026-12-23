package com.otusfoss.core.designsystem.mail.subscriptions.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.StripButton
import com.otusfoss.core.designsystem.shared.controls.elements.textEnterSpec
import com.otusfoss.core.designsystem.shared.controls.elements.textExitSpec
import com.otusfoss.core.designsystem.shared.people.components.ChipAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonBadge
import com.otusfoss.core.designsystem.shared.people.elements.BadgedAvatar
import com.otusfoss.core.designsystem.shared.rows.components.EntryCard
import com.otusfoss.core.designsystem.shared.rows.components.EntryNeighbors
import com.otusfoss.core.designsystem.shared.rows.components.EntryTaps
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.rows.EntryTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.StripTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.SubscriptionTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/** Where a [SubscriptionEntry]'s newsletter stands. */
public enum class SubscriptionStatus {
    Subscribed,
    Unsubscribed,

    /** Its mail names no way to leave it, so the row offers none. */
    NoWayOut,
}

/** What a [SubscriptionEntry] says about its newsletter. */
public class SubscriptionText(
    public val name: String,
    /** The second line, such as when it last sent. */
    public val detail: String,
    /**
     * What a screen reader says for [detail], which alone does not say what it dates. It also names
     * the account the row's badge shows.
     */
    public val detailDescription: String,
)

/** The whole row for a screen reader, which hears a description in place of all text in the row. */
private fun SubscriptionText.description(status: SubscriptionStatus): String =
    listOfNotNull(name, detailDescription, UNSUBSCRIBED.takeIf { status == SubscriptionStatus.Unsubscribed })
        .joinToString()

private const val UNSUBSCRIBED = "Unsubscribed"

/**
 * One newsletter on an [EntryCard], as mail is in the inbox: the [avatar], the [text]'s name over
 * its `text2` detail, then Unsubscribe, or a quiet Unsubscribed once [status] says so. A row too
 * narrow for both, as with large text, puts the button under the text. A tap on the row is
 * [onOpen]. [neighbors] rounds the card less where other rows touch it. [badge] on the avatar is the
 * account the newsletter comes to, for a list that mixes accounts.
 */
@Composable
public fun SubscriptionEntry(
    text: SubscriptionText,
    avatar: ChipAvatar,
    status: SubscriptionStatus,
    onOpen: () -> Unit,
    onUnsubscribe: () -> Unit,
    modifier: Modifier = Modifier,
    neighbors: EntryNeighbors = EntryNeighbors(),
    badge: ChipAvatar? = null,
) {
    BoxWithConstraints(modifier) {
        val scale = LocalDensity.current.fontScale.coerceAtLeast(1f)
        val stacked = maxWidth / scale < SubscriptionTokens.sideBySideMinWidth
        val action: @Composable (Alignment) -> Unit = { alignment ->
            SubscriptionAction(text.name, status, alignment, onUnsubscribe)
        }
        EntryCard(
            EntryTaps(onOpen),
            { BadgedAvatar(badge?.let { { PersonBadge(it) } }) { PersonAvatar(avatar, EntryTokens.avatarSize) } },
            Modifier.semantics(mergeDescendants = true) { contentDescription = text.description(status) },
            neighbors = neighbors,
            verticalAlignment = if (stacked) Alignment.Top else Alignment.CenterVertically,
        ) {
            if (stacked) {
                Column(Modifier.weight(1f), Arrangement.spacedBy(SubscriptionTokens.stackGap)) {
                    NameAndDetail(text)
                    action(Alignment.CenterStart)
                }
            } else {
                NameAndDetail(text, Modifier.weight(1f))
                action(Alignment.CenterEnd)
            }
        }
    }
}

@Composable
private fun NameAndDetail(
    text: SubscriptionText,
    modifier: Modifier = Modifier,
) {
    Column(modifier, Arrangement.spacedBy(InboxTokens.lineGap)) {
        FadingText(
            text.name,
            Modifier,
            OtusColors.text1,
            InboxTokens.compactTitleSize,
            lineHeight = InboxTokens.compactTitleLineHeight,
        )
        FadingText(
            text.detail,
            Modifier,
            OtusColors.text2,
            InboxTokens.compactLineSize,
            lineHeight = InboxTokens.compactLineHeight,
        )
    }
}

/** The button, or the state it leaves behind, crossfading as one turns into the other. */
@Composable
private fun SubscriptionAction(
    name: String,
    status: SubscriptionStatus,
    alignment: Alignment,
    onUnsubscribe: () -> Unit,
) {
    val scale = LocalMotionScale.current
    AnimatedContent(
        status,
        contentAlignment = alignment,
        transitionSpec = {
            (fadeIn(textEnterSpec(scale)) togetherWith fadeOut(textExitSpec(scale)))
                .using(SizeTransform { _, _ -> textEnterSpec(scale) })
        },
        label = "Subscription",
    ) { shown ->
        // A row with no way out shows neither.
        if (shown == SubscriptionStatus.Subscribed) UnsubscribeButton(name, onUnsubscribe)
        if (shown == SubscriptionStatus.Unsubscribed) UnsubscribedLabel()
    }
}

@Composable
private fun UnsubscribeButton(
    name: String,
    onClick: () -> Unit,
) {
    StripButton(
        "Unsubscribe",
        icon = null,
        height = StripTokens.buttonHeight,
        onClick = onClick,
        modifier = Modifier.semantics { contentDescription = "Unsubscribe from $name" },
        maxLabelWidth = Dp.Infinity,
    )
}

/** As tall as the button, so leaving a list moves no row. */
@Composable
private fun UnsubscribedLabel() {
    Box(Modifier.heightIn(min = Sizes.touchTarget), contentAlignment = Alignment.Center) {
        Text(
            UNSUBSCRIBED,
            Modifier.padding(horizontal = StripTokens.buttonPadding),
            style = panelTextStyle(),
            color = OtusColors.text2,
            fontSize = StripTokens.buttonTextSize,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}
