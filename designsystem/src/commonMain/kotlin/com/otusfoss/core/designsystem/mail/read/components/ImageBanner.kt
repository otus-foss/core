package com.otusfoss.core.designsystem.mail.read.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.feedback.components.Banner
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import org.jetbrains.compose.resources.DrawableResource

/**
 * A [Banner] with a muted icon at the top of a message body, such as "Images blocked for privacy"
 * with Show. The same banner changes its text and buttons after the step, such as "Images shown"
 * with Hide and Always.
 */
@Composable
public fun ImageBanner(
    icon: DrawableResource,
    text: String,
    actions: List<UiAction>,
    modifier: Modifier = Modifier,
) {
    Banner(icon, text, actions, modifier, iconColor = OtusColors.text3)
}
