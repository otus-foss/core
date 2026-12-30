package com.otusfoss.core.designsystem.shared.controls.elements

/** Opens [url] outside the app; a link no installed app opens does nothing. */
public fun openLink(
    open: (String) -> Unit,
    url: String,
) {
    try {
        open(url)
    } catch (expected: IllegalArgumentException) {
        // No installed app opens this link, so the tap does nothing.
    }
}
