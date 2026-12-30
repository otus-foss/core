package com.otusfoss.core.scheduling

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Runnable
import kotlin.coroutines.CoroutineContext

/** Threads that run nothing until a test says so, which shows what the scheduler let through. */
internal class HeldThreads : CoroutineDispatcher() {
    private val started = ArrayDeque<Runnable>()

    /** How many tasks have a place now. */
    val running: Int get() = started.size

    override fun dispatch(
        context: CoroutineContext,
        block: Runnable,
    ) {
        started.addLast(block)
    }

    /** Ends the task that has run longest. */
    fun endFirst() = started.removeFirst().run()

    fun endAll() {
        while (started.isNotEmpty()) endFirst()
    }
}
