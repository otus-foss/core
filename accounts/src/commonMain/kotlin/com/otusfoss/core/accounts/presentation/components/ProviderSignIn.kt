package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.otusfoss.core.accounts.domain.AccountService
import com.otusfoss.core.accounts.domain.SignInProvider
import com.otusfoss.core.accounts.presentation.AccountsState
import com.otusfoss.core.accounts.presentation.ConnectStatus
import com.otusfoss.core.accounts.presentation.message
import com.otusfoss.core.designsystem.shared.controls.elements.ActionButton
import com.otusfoss.core.designsystem.shared.pages.components.PageNote
import com.otusfoss.core.designsystem.shared.rows.components.Collapsible
import com.otusfoss.core.designsystem.theme.colors.OtusColors
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.layout.PageTokens
import com.otusfoss.core.designsystem.theme.typography.panelTextStyle

/**
 * The button that signs in with [provider] in the browser. It says when it waits for the browser,
 * and a sign-in that failed says why below, with the same button to try again.
 */
@Composable
internal fun ProviderSignIn(
    provider: SignInProvider,
    state: AccountsState,
    service: AccountService,
) {
    val status = state.status
    val own = status.takeIf { state.provider == provider }
    val enabled = status != ConnectStatus.WaitingForBrowser && status != ConnectStatus.Connecting
    val label =
        when (own) {
            ConnectStatus.WaitingForBrowser -> "Waiting for the browser…"
            ConnectStatus.Connecting -> "Connecting…"
            is ConnectStatus.Failed -> "Try again"
            else -> "Sign in with ${provider.name}"
        }
    // More room than between fields, so this reads as another way in and not as part of the form.
    Column(Modifier.padding(bottom = Spacing.xl)) {
        ActionButton(label, { state.signIn(provider) }, Modifier.fillMaxWidth(), enabled = enabled) {
            // A server's name can be long enough to wrap, and a wrapped label must stay centered.
            Text(
                label,
                style = panelTextStyle(),
                color = if (enabled) OtusColors.text1 else OtusColors.text3,
                textAlign = TextAlign.Center,
            )
        }
        FoldingPart((own as? ConnectStatus.Failed)?.reason?.message(service)) { PageNote(it) }
    }
}

/**
 * [content] for [value], a row's gap below what is above it, which unfolds when there is a value
 * and folds away when there is none. Screen readers hear it when it appears.
 */
@Composable
internal fun <T : Any> FoldingPart(
    value: T?,
    content: @Composable (T) -> Unit,
) {
    // What folds away keeps its content until it is gone.
    var shown by remember { mutableStateOf(value) }
    if (value != null) shown = value
    Collapsible(value != null, Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Box(Modifier.padding(top = PageTokens.rowGap)) { shown?.let { content(it) } }
    }
}
