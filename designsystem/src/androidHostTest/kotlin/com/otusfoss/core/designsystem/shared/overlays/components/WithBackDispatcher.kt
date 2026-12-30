package com.otusfoss.core.designsystem.shared.overlays.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.navigationevent.NavigationEventInput
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.rememberNavigationEventDispatcherOwner

/**
 * Gives [content] a root back dispatcher, which the test activity does not provide. A test goes back
 * through [back].
 */
@Composable
internal fun WithBackDispatcher(
    back: NavigationEventInput? = null,
    content: @Composable () -> Unit,
) {
    val owner = rememberNavigationEventDispatcherOwner(parent = null)
    // Once only: a dispatcher that was given the same input twice never finishes closing.
    LaunchedEffect(owner) { if (back != null) owner.navigationEventDispatcher.addInput(back) }
    CompositionLocalProvider(LocalNavigationEventDispatcherOwner provides owner, content = content)
}
