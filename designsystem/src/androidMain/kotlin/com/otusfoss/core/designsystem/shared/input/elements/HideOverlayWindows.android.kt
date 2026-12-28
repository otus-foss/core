package com.otusfoss.core.designsystem.shared.input.elements

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.os.Build
import android.view.Window
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import java.util.WeakHashMap

@Composable
public actual fun HideOverlayWindows() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val window = LocalView.current.context.windowThatMayHideOverlays() ?: return
    DisposableEffect(window) {
        window.askToHideOverlays(1)
        onDispose { window.askToHideOverlays(-1) }
    }
}

/**
 * The activity's window, which also covers a sheet's own window, since one window that asks hides
 * all overlays. Null without the permission, which Android throws for: the module's manifest asks
 * for it, and an install grants it.
 */
private fun Context.windowThatMayHideOverlays(): Window? =
    activity()?.window?.takeIf { checkSelfPermission(Manifest.permission.HIDE_OVERLAY_WINDOWS) == PERMISSION_GRANTED }

/** How many places ask, by window, so one that leaves does not show overlays over another that stays. */
private val asking = WeakHashMap<Window, Int>()

@RequiresApi(Build.VERSION_CODES.S)
private fun Window.askToHideOverlays(change: Int) {
    val count = (asking[this] ?: 0) + change
    asking[this] = count
    setHideOverlayWindows(count > 0)
}

private tailrec fun Context.activity(): Activity? =
    this as? Activity ?: (this as? ContextWrapper)?.baseContext?.activity()
