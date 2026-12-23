package com.otusfoss.core.designsystem.shared.pages.components

import androidx.compose.ui.test.junit4.v2.createComposeRule
import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_add
import com.otusfoss.core.designsystem.resources.symbol_chevron_right
import com.otusfoss.core.designsystem.resources.symbol_download
import com.otusfoss.core.designsystem.screenshot.screenshot
import com.otusfoss.core.designsystem.shared.controls.elements.IconButton
import com.otusfoss.core.designsystem.shared.controls.elements.IconButtonLook
import com.otusfoss.core.designsystem.shared.controls.elements.Symbol
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.WithBackDispatcher
import com.otusfoss.core.designsystem.shared.settings.components.SettingRow
import com.otusfoss.core.designsystem.shared.settings.components.SettingToggleRow
import com.otusfoss.core.designsystem.shared.settings.elements.ValueButton
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

@RunWith(RobolectricTestRunner::class)
class PageScaffoldScreenshotTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun withSections() =
        compose.screenshot("page_scaffold_sections") {
            PageScaffold("Settings", navigationLabel = "Open navigation", onNavigation = {}) {
                PageSection("Reading") {
                    SettingToggleRow("Mark read on open", checked = true, {})
                    SettingRow("Swipe actions", {}) { Symbol(Res.drawable.symbol_chevron_right) }
                }
                PageSection("Appearance") {
                    SettingRow("Theme", {}) { ValueButton("Otus") }
                }
                PageNote("Changes apply to every account on this device.")
            }
        }

    @Test
    fun subpage() =
        compose.screenshot("page_scaffold_subpage") {
            WithBackDispatcher {
                Subpage("Notifications", onBack = {}) {
                    SettingToggleRow("New mail", checked = true, {}, description = "Inbox only")
                    SettingToggleRow("Sound", checked = false, {})
                }
            }
        }

    @Test
    fun subpageWithAction() =
        compose.screenshot("page_scaffold_subpage_action") {
            WithBackDispatcher {
                Subpage(
                    "Templates",
                    onBack = {},
                    action = {
                        IconButton(
                            "Add template",
                            {},
                            look = IconButtonLook.Bare,
                        ) { Symbol(Res.drawable.symbol_add) }
                    },
                ) {
                    SettingRow("Opening hours", {}) { Symbol(Res.drawable.symbol_chevron_right) }
                }
            }
        }
}
