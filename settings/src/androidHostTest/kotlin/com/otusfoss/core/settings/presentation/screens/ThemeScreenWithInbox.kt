package com.otusfoss.core.settings.presentation.screens

import androidx.compose.runtime.Composable
import com.otusfoss.core.designsystem.mail.inbox.components.InboxPhonePanel
import com.otusfoss.core.designsystem.mail.inbox.components.InboxPhoneScreen
import com.otusfoss.core.settings.presentation.ThemeSettingsState

/** The Theme page as an app with an inbox on its phone shows it. */
@Composable
internal fun ThemeScreenWithInbox(state: ThemeSettingsState) {
    ThemeSettingsScreen(
        state,
        onBack = {},
        phoneScreen = { palette, phone -> InboxPhoneScreen(palette, phone) },
        phonePanel = { InboxPhonePanel(it) },
    )
}
