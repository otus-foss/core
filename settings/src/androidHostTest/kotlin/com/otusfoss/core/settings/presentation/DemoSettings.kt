package com.otusfoss.core.settings.presentation

import androidx.compose.ui.graphics.Color
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_inbox
import com.otusfoss.core.designsystem.resources.symbol_newspaper
import com.otusfoss.core.designsystem.resources.symbol_notifications
import com.otusfoss.core.designsystem.resources.symbol_palette
import com.otusfoss.core.designsystem.resources.symbol_person
import com.otusfoss.core.designsystem.resources.symbol_swipe_left
import com.otusfoss.core.designsystem.resources.symbol_text_fields
import com.otusfoss.core.designsystem.shared.feedback.components.InfoText
import com.otusfoss.core.designsystem.shared.selection.components.ChoiceOptions
import com.otusfoss.core.designsystem.shared.selection.components.ChoiceRow
import com.otusfoss.core.designsystem.shared.selection.components.ChoiceSheet
import com.otusfoss.core.designsystem.theme.colors.ThemeChoice
import com.otusfoss.core.designsystem.theme.colors.ThemeColor
import com.otusfoss.core.settings.presentation.components.ChoiceRowSpec
import com.otusfoss.core.settings.presentation.components.PageRowSpec
import com.otusfoss.core.settings.presentation.components.SettingsSectionSpec
import com.otusfoss.core.settings.presentation.components.ToggleRowSpec
import com.otusfoss.core.settings.presentation.components.sections
import com.otusfoss.core.settings.presentation.components.waitingOn

/** Fixed settings pages and themes for the settings screenshots. */
internal object DemoSettings {
    private val swipeOptions = listOf("Archive", "Delete", "Mark read")

    /** A page's rows: toggles, a choice, a subpage, and a row waiting on another setting. */
    val sections =
        listOf(
            SettingsSectionSpec(
                "Reading",
                listOf(
                    ToggleRowSpec("Mark read on open", checked = true, {}, Res.drawable.symbol_inbox),
                    ToggleRowSpec(
                        "Load remote images",
                        checked = false,
                        {},
                        description = "Senders can tell when you open their mail",
                    ),
                    ToggleRowSpec("Group by conversation", checked = true, {}).waitingOn("Needs Load remote images"),
                ),
                info = InfoText("Reading", "Applies to every account on this device."),
            ),
            SettingsSectionSpec(
                "Gestures",
                listOf(
                    ChoiceRowSpec(
                        "Swipe left",
                        "Archive",
                        { onDismiss ->
                            ChoiceSheet(
                                "Swipe left",
                                ChoiceOptions(swipeOptions, selected = "Archive"),
                                row = { ChoiceRow(it) },
                                onSelect = {},
                                onDismiss = onDismiss,
                            )
                        },
                        swipeOptions,
                        Res.drawable.symbol_swipe_left,
                    ),
                    PageRowSpec("Text size", {}, value = "Large", icon = Res.drawable.symbol_text_fields),
                    PageRowSpec(
                        "Signature",
                        {},
                        description = "Added below new messages",
                    ).waitingOn("Connect an account first"),
                ),
            ),
        )

    /** The settings home: top-level pages holding settings, some waiting on others. */
    val index =
        settingsIndex {
            page("Accounts", {}, Res.drawable.symbol_person, summary = "ada@example.org and 1 more") {
                setting("Signature", "Sent from Otus")
            }
            page("Appearance", {}, Res.drawable.symbol_palette, summary = "Theme, font, and date format") {
                section("Look") {
                    setting("Theme", "Otus", options = listOf("Otus", "Light", "Black"))
                    toggle("Show avatars in the mail list", on = true)
                }
            }
            page("Notifications", {}, Res.drawable.symbol_notifications, summary = "New mail and sounds") {
                toggle("New mail", on = false)
                unavailable("Turn on New mail first") { toggle("Mail sound", on = true) }
            }
            page("Gestures", {}, Res.drawable.symbol_swipe_left, summary = "Swipes and long presses") {
                sections(sections.drop(1))
            }
            page("Changelog", {}, Res.drawable.symbol_newspaper, startsGroup = true)
        }

    /** A custom theme made from Otus with a darker page. */
    val custom = ThemeChoice().withColor(ThemeColor.Page, Color(0xFF101828))
}
