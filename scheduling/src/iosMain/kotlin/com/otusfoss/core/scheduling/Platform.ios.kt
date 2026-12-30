package com.otusfoss.core.scheduling

import platform.Foundation.NSLock
import platform.Foundation.NSProcessInfo

public actual fun availableProcessors(): Int = NSProcessInfo.processInfo.processorCount.toInt()

internal actual fun newLock(): Lock =
    object : Lock {
        private val lock = NSLock()

        override fun lock() = lock.lock()

        override fun unlock() = lock.unlock()
    }
