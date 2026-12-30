package com.otusfoss.core.scheduling

/** How many processors the device has. */
public expect fun availableProcessors(): Int

/** Held for the few steps that change the line, never while work runs. */
internal interface Lock {
    fun lock()

    fun unlock()
}

internal expect fun newLock(): Lock
