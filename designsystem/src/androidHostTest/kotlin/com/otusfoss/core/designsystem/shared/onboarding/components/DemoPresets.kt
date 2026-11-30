package com.otusfoss.core.designsystem.shared.onboarding.components

import com.otusfoss.core.designsystem.resources.Res
import com.otusfoss.core.designsystem.resources.symbol_image
import com.otusfoss.core.designsystem.resources.symbol_notifications
import com.otusfoss.core.designsystem.resources.symbol_public
import com.otusfoss.core.designsystem.resources.symbol_swipe_left

/** Made-up presets for the onboarding screenshots. */
internal object DemoPresets {
    val private =
        PresetChoice(
            "Private",
            listOf(
                PresetMark(Res.drawable.symbol_image, on = false, "Images", "Ask first"),
                PresetMark(Res.drawable.symbol_public, on = true, "Icons", "DuckDuckGo"),
                PresetMark(Res.drawable.symbol_notifications, on = true, "Alerts", "Inbox"),
            ),
        )

    val relaxed =
        PresetChoice(
            "Relaxed",
            listOf(
                PresetMark(Res.drawable.symbol_image, on = true, "Images", "Always"),
                PresetMark(Res.drawable.symbol_swipe_left, on = true, "Swipes", "Archive, Delete"),
                PresetMark(Res.drawable.symbol_notifications, on = false, "Alerts", "Off"),
            ),
            note = "Edited",
        )
}
