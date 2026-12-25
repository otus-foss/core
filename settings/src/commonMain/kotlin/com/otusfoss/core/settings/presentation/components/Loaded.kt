package com.otusfoss.core.settings.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** What [load] gives for [key], worked out off the main thread, or null until then. */
@Composable
internal fun <T : Any> loaded(
    key: Any? = null,
    load: suspend () -> T,
): State<T?> = produceState<T?>(null, key) { value = withContext(Dispatchers.Default) { load() } }
