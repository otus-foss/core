package com.otusfoss.core.designsystem.shared.input.elements

import androidx.compose.runtime.Composable

/**
 * While this is in the composition, the windows of other apps drawn over this one are hidden, so
 * none covers a field for a password or a server address. Android 12 and later do this; earlier
 * versions and iOS do nothing here. A password [InputField] asks for it on its own.
 */
@Composable
public expect fun HideOverlayWindows()
