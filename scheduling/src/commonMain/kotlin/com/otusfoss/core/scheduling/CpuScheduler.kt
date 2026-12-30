package com.otusfoss.core.scheduling

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.coroutines.ContinuationInterceptor
import kotlin.coroutines.CoroutineContext

/**
 * Shares [threads] between an app's CPU work by its [WorkPriority]. Apps use the one of the process,
 * [shared]; a test makes its own, for a device with as many [processors] as it likes.
 *
 * It hands out dispatchers, so a task has its place only while its code runs on a thread. Work that
 * suspends, for a server, a lock, or other work here, gives its place up and lines up again after.
 * Work inside work can therefore never wait for a place its own caller holds, and cancelled work
 * leaves none behind. Nothing interrupts a running task: long work calls `yield` between its steps.
 *
 * It is for the processor only. Files and the network stay on `Dispatchers.IO`. See docs/scheduling.md.
 */
public class CpuScheduler(
    processors: Int = availableProcessors(),
    private val threads: CoroutineDispatcher = Dispatchers.Default,
) {
    private val lock = newLock()
    private val line = WorkLine(processors)
    private val plain = WorkPriority.entries.map { Place(it, isModel = false) }
    private val models = WorkPriority.entries.map { Place(it, isModel = true) }

    /** Runs work of [priority]. */
    public fun on(priority: WorkPriority): CoroutineDispatcher = plain[priority.ordinal]

    /**
     * Runs a model, one inference on one thread. An inference of any priority keeps to the limit for
     * models as well as the one for all background work, so models never take what the screen needs.
     * [priority] says which goes first: [WorkPriority.High] for a mail on screen, before all background work.
     */
    public fun model(priority: WorkPriority = WorkPriority.Low): CoroutineDispatcher = models[priority.ordinal]

    /**
     * Where shared steps run, such as decoding saved objects: in the caller's place when the caller
     * already runs here, else on [otherwise]. The same step then goes first for a list on screen and
     * last for work done ahead.
     */
    public suspend fun inherited(otherwise: WorkPriority): CoroutineContext =
        (currentCoroutineContext()[ContinuationInterceptor] as? Place)?.takeIf { it.owner === this } ?: on(otherwise)

    /** Runs [work] while background work keeps to one task at a time, as during a scroll. */
    public suspend fun <T> eased(work: suspend () -> T): T {
        change { eased++ }
        try {
            return work()
        } finally {
            change { eased-- }
        }
    }

    /** Keeps background work [eased] whenever [busy] is true. It returns when [busy] ends. */
    public suspend fun easedWhile(busy: Flow<Boolean>): Unit =
        busy.distinctUntilChanged().collectLatest { if (it) eased { awaitCancellation() } }

    /** Changes the line, then starts what has a place now. The threads are asked outside the lock. */
    private fun change(update: WorkLine.() -> Unit) {
        lock.lock()
        val ready =
            try {
                line.update()
                line.takeReady()
            } finally {
                lock.unlock()
            }
        ready.forEach { threads.dispatch(it.context, Runnable { run(it) }) }
    }

    private fun run(task: WorkTask) {
        try {
            task.block.run()
        } finally {
            change { ended(task) }
        }
    }

    private inner class Place(
        private val priority: WorkPriority,
        private val isModel: Boolean,
    ) : CoroutineDispatcher() {
        val owner get() = this@CpuScheduler

        override fun dispatch(
            context: CoroutineContext,
            block: Runnable,
        ) = if (priority == WorkPriority.Immediate && !isModel) {
            threads.dispatch(context, block)
        } else {
            change { add(WorkTask(priority, isModel, context, block)) }
        }

        override fun toString() = if (isModel) "CpuScheduler.$priority.model" else "CpuScheduler.$priority"
    }

    public companion object {
        /** The scheduler of this process. Everything the app computes shares it. */
        public val shared: CpuScheduler by lazy { CpuScheduler() }
    }
}
