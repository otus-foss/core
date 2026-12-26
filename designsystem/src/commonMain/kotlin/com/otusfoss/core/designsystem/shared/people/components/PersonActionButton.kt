package com.otusfoss.core.designsystem.shared.people.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.LocalContentColor
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.controls.elements.FadingText
import com.otusfoss.core.designsystem.theme.tokens.controls.ControlTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * An [ActionButton] for something done as [person], such as "Continue as" followed by their avatar
 * and name. A name that does not fit fades out. Screen readers hear [action] and the name as one label.
 */
@Composable
public fun PersonActionButton(
    action: String,
    person: NamedAvatar,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
) {
    val label = "$action ${person.name}"
    ActionButton(label, onClick, modifier, primary, enabled) {
        val color = LocalContentColor.current
        Row(
            Modifier.clearAndSetSemantics { text = AnnotatedString(label) },
            horizontalArrangement = Arrangement.spacedBy(ControlTokens.buttonAvatarGap),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(action, style = panelTextStyle(), color = color, fontWeight = FontWeight.SemiBold, maxLines = 1)
            PersonAvatar(person.avatar, ControlTokens.buttonAvatarSize)
            FadingText(person.name, Modifier.weight(1f, fill = false), color, fontWeight = FontWeight.SemiBold)
        }
    }
}
