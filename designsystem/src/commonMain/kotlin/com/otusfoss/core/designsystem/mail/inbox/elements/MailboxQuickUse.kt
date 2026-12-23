package com.otusfoss.core.designsystem.mail.inbox.elements

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.controls.elements.controlPressFeedback
import com.otusfoss.core.designsystem.shared.controls.elements.textEnterSpec
import com.otusfoss.core.designsystem.shared.controls.elements.textExitSpec
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.motion.LocalMotionScale
import com.otusfoss.core.designsystem.theme.tokens.core.Sizes
import com.otusfoss.core.designsystem.theme.tokens.rows.FolderTokens
import com.otusfoss.core.designsystem.theme.tokens.rows.InboxTokens
import com.otusfoss.core.designsystem.theme.typography.growingWithText

/**
 * A small pill that hands over what a message is for straight from the mailbox, without opening
 * it, such as its one-time code to copy. It is as tall as a row's text line, so a row that shows it
 * keeps its height, and grows with the text size. Compose widens its touch area to the minimum
 * touch target without changing the layout.
 */
@Composable
public fun MailboxQuickUse(
    action: UiAction,
    modifier: Modifier = Modifier,
) {
    val interactions = remember { MutableInteractionSource() }
    Surface(
        modifier
            .clickable(
                interactions,
                indication = null,
                enabled = action.enabled,
                role = Role.Button,
                onClick = action.onClick,
            ).controlPressFeedback(interactions),
        shape = CircleShape,
        color = OtusColors.bgDark,
        contentColor = if (action.enabled) OtusColors.text1 else OtusColors.text3,
        border = BorderStroke(Sizes.borderWidth, OtusColors.bgLight),
    ) {
        Row(
            Modifier
                .height(InboxTokens.quickUseHeight.growingWithText())
                .padding(horizontal = InboxTokens.quickUsePadding),
            horizontalArrangement = Arrangement.spacedBy(InboxTokens.markGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            action.symbol?.let { Symbol(it, size = FolderTokens.markSize) }
            key(action.symbol) { QuickUseLabel(action.label) }
        }
    }
}

/** A cached delivery date can replace "Track" while the row is on screen. */
@Composable
private fun QuickUseLabel(label: String) {
    val scale = LocalMotionScale.current
    AnimatedContent(
        targetState = label,
        modifier = Modifier.clearAndSetSemantics { text = AnnotatedString(label) },
        contentAlignment = Alignment.CenterEnd,
        transitionSpec = {
            (fadeIn(textEnterSpec(scale)) togetherWith fadeOut(textExitSpec(scale))).using(
                SizeTransform { _, _ -> textEnterSpec(scale) },
            )
        },
        label = "Inbox shortcut",
    ) {
        FadingText(
            AnnotatedString(it),
            Modifier,
            LocalTextStyle.current.merge(fontSize = InboxTokens.quickUseTextSize, fontWeight = FontWeight.SemiBold),
        )
    }
}
