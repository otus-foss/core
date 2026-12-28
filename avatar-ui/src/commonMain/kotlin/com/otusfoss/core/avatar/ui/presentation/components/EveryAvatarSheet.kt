package com.otusfoss.core.avatar.ui.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.otusfoss.core.avatar.ContactAvatar
import com.otusfoss.core.avatar.ui.presentation.EveryAvatarEdit
import com.otusfoss.core.avatar.ui.presentation.OwnAddress
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.people.components.PersonAvatar
import com.otusfoss.core.designsystem.shared.selection.components.PickMark
import com.otusfoss.core.designsystem.shared.selection.components.PickRow
import com.otusfoss.core.designsystem.theme.tokens.people.AvatarTokens

/**
 * Edits one avatar for every address of [edit]. When some addresses already have an
 * avatar of their own, asks which of them the new one replaces. Shows nothing without
 * addresses.
 */
@Composable
internal fun EveryAvatarSheet(
    edit: EveryAvatarEdit,
    onDismiss: () -> Unit,
) {
    val addresses = edit.addresses
    if (addresses.isEmpty()) return
    var asking by remember { mutableStateOf<EveryAvatarChoice?>(null) }
    val choice = asking
    val asked = choice?.addresses ?: addresses
    // Read while the user edits, so the question has them when it opens.
    val sharedCards by produceState<List<Set<OwnAddress>>?>(null, asked) { value = edit.sharedCards(asked) }
    if (choice == null) {
        AvatarEditorSheet(
            "Every address",
            addresses.map { it.email.substringAfterLast('@').lowercase() }.distinct().singleOrNull(),
            edit.shown,
            pickPhoto = edit.pickPhoto,
            onSave = { avatar ->
                val replaced = edit.replaced(avatar)
                if (replaced.isEmpty()) {
                    edit.saveAll(addresses, avatar)
                } else {
                    asking = EveryAvatarChoice(avatar, addresses, replaced)
                }
            },
            // A save that asks first keeps the editor until the user answers.
            onDismiss = { if (asking == null) onDismiss() },
            savesShownPhoto = true,
        )
    } else {
        ReplaceSheet(edit, choice, sharedCards, onDismiss)
    }
}

/**
 * Lists the addresses the new avatar would replace, each beside the avatar it has now, all ticked.
 * The user unticks the ones that keep theirs; the button saves the avatar to the ticked ones and
 * to every address that had none. Addresses on one of the [sharedCards] tick together, since one card
 * holds one avatar. The button waits until they are known. An address listed for several accounts says
 * under it whose each row is.
 */
@Composable
private fun ReplaceSheet(
    edit: EveryAvatarEdit,
    choice: EveryAvatarChoice,
    sharedCards: List<Set<OwnAddress>>?,
    onDismiss: () -> Unit,
) {
    var unticked by remember(choice) { mutableStateOf(emptySet<OwnAddress>()) }
    val kept = unticked.withCardsOf(sharedCards.orEmpty())
    val ticked = choice.replaced.toSet() - kept
    val repeated =
        choice.replaced
            .groupingBy { it.email.lowercase() }
            .eachCount()
            .filterValues { it > 1 }
            .keys
    val label =
        when {
            kept.isEmpty() -> "Replace all"
            ticked.isEmpty() -> "Keep all"
            else -> "Replace ${ticked.size}"
        }
    SheetFrame(
        if (choice.replaced.size == 1) "Replace 1 avatar?" else "Replace ${choice.replaced.size} avatars?",
        onDismiss,
        done =
            UiAction(label, enabled = sharedCards != null, onClick = {
                edit.saveAll(choice.addresses - kept, choice.avatar)
                onDismiss()
            }),
    ) {
        // Many addresses scroll, so the header above them stays on the sheet.
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())) {
            choice.replaced.forEach { address ->
                val avatar = edit.avatarOf(address)
                PickRow(
                    address.email,
                    subtitle = address.account.name.takeIf { address.email.lowercase() in repeated },
                    PickMark(address in ticked, multiple = true),
                    {
                        unticked =
                            if (address in ticked) {
                                unticked + address
                            } else {
                                unticked - setOf(address).withCardsOf(sharedCards.orEmpty())
                            }
                    },
                    leading = { PersonAvatar(avatar, AvatarTokens.size) },
                )
            }
        }
    }
}

/** These addresses and every other on one of [cards] with one of them. */
private fun Set<OwnAddress>.withCardsOf(cards: List<Set<OwnAddress>>): Set<OwnAddress> =
    this + cards.filter { card -> card.any(::contains) }.flatten()

/**
 * A new avatar waiting for the user to say whether it replaces [replaced]' own. [addresses] are the
 * ones there were when the user asked, so one added later is not written.
 */
private class EveryAvatarChoice(
    val avatar: ContactAvatar?,
    val addresses: List<OwnAddress>,
    val replaced: List<OwnAddress>,
)
