package com.otusfoss.core.accounts.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.otusfoss.core.designsystem.theme.tokens.core.Spacing
import com.otusfoss.core.designsystem.theme.tokens.people.AvatarTokens

/**
 * Several accounts of [appName] to pick from, with a bar at [side] that connects the picked ones. All are
 * picked at first, so connecting every one takes a single tap.
 */
@Composable
internal fun OfferedAccountsCard(
    accounts: List<Pair<OfferedAccount, NamedAvatar>>,
    appName: String,
    primary: Boolean,
    enabled: Boolean,
    side: DockSide,
    onConnect: (List<OfferedAccount>) -> Unit,
) {
    var left by rememberSaveable { mutableStateOf(emptyList<String>()) }
    val picked = accounts.map { it.first }.filter { it.id !in left }
    val canConnect = enabled && picked.isNotEmpty()
    DockedCard(
        bar = { DockedCardButton(connectLabel(picked.size, appName), { onConnect(picked) }, canConnect) },
        side = side,
        primary = primary && canConnect,
    ) {
        Column(Modifier.padding(vertical = Spacing.xs)) {
            accounts.forEach { (account, person) ->
                val isPicked = account.id !in left
                PickRow(
                    person.name,
                    subtitle = null,
                    PickMark(isPicked, multiple = true, PickStyle.CheckCircle),
                    onClick = { left = if (isPicked) left + account.id else left - account.id }.takeIf { enabled },
                ) { PersonAvatar(person.avatar, AvatarTokens.menuSize) }
            }
        }
    }
}

private fun connectLabel(
    count: Int,
    appName: String,
): String =
    when (count) {
        0 -> "Select an account"
        1 -> "Connect 1 $appName account"
        else -> "Connect $count $appName accounts"
    }
