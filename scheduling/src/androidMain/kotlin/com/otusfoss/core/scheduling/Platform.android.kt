package com.otusfoss.core.scheduling

import java.util.concurrent.locks.ReentrantLock

public actual fun availableProcessors(): Int = Runtime.getRuntime().availableProcessors()

internal actual fun newLock(): Lock =
    object : Lock {
        private val lock = ReentrantLock()

        override fun lock() = lock.lock()

        override fun unlock() = lock.unlock()
    }
