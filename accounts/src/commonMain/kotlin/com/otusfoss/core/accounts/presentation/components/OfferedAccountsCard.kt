package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.otusfoss.core.accounts.domain.OfferedAccount
import com.otusfoss.core.designsystem.shared.people.components.NamedAvatar
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.rows.components.DockSide
import com.otusfoss.core.designsystem.shared.rows.components.DockedCard
import com.otusfoss.core.designsystem.shared.rows.components.DockedCardButton
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickRow
import com.otusfoss.core.designsystem.shared.selection.components.PickStyle
import com.otusfoss.core.designsystem.theme.tokens.onboarding.OnboardingTokens

/**
 * Several accounts of [appName] to pick from, with a bar at [side] that connects the picked ones, which
 * are all but the unticked ones. [draft] keeps those, since the card can leave the page and come back.
 * Rows that read the same say which server each is on.
 */
@Composable
internal fun OfferedAccountsCard(
    accounts: List<Pair<OfferedAccount, NamedAvatar>>,
    appName: String,
    primary: Boolean,
    enabled: Boolean,
    side: DockSide,
    draft: ConnectDraft,
    onConnect: (List<OfferedAccount>) -> Unit,
) {
    val picked = accounts.map { it.first }.filter { it.id !in draft.unticked }
    val canConnect = enabled && picked.isNotEmpty()
    val names = accounts.groupingBy { (_, person) -> person.name }.eachCount()
    DockedCard(
        bar = { DockedCardButton(connectLabel(picked.size, appName), { onConnect(picked) }, canConnect) },
        side = side,
        primary = primary && canConnect,
    ) {
        Column(Modifier.padding(vertical = OnboardingTokens.offerPadding)) {
            accounts.forEach { (account, person) ->
                val isPicked = account.id !in draft.unticked
                PickRow(
                    person.name,
                    subtitle = account.serverHost.takeIf { names.getValue(person.name) > 1 },
                    PickMark(isPicked, multiple = true, PickStyle.CheckCircle),
                    modifier = Modifier.heightIn(min = OnboardingTokens.offerHeight),
                    onClick = { draft.toggle(account.id) }.takeIf { enabled },
                ) { PersonAvatar(person.avatar, OnboardingTokens.offerAvatar) }
            }
        }
    }
}

private val OfferedAccount.serverHost: String get() = sessionUrl.substringAfter("://").substringBefore('/')

private fun connectLabel(
    count: Int,
    appName: String,
): String =
    when (count) {
        0 -> "Select an account"
        1 -> "Connect 1 $appName account"
        else -> "Connect $count $appName accounts"
    }
