package com.otusfoss.core.scheduling

import kotlinx.coroutines.Runnable
import kotlin.coroutines.CoroutineContext

/** One piece of work between two suspensions. */
internal class WorkTask(
    val priority: WorkPriority,
    val isModel: Boolean,
    val context: CoroutineContext,
    val block: Runnable,
) {
    /** A model takes a processor for long, so it keeps to the background's places for whomever it runs. */
    val isBackground: Boolean get() = isModel || priority >= WorkPriority.Normal
}

/**
 * The tasks that wait and how many run, for a device with [processors]. It decides who is next and
 * touches no thread itself; [CpuScheduler] locks around every call.
 */
internal class WorkLine(
    processors: Int,
) {
    /** `Dispatchers.Default` has at least two threads, also on a single processor. */
    private val threads = processors.coerceAtLeast(2)
    private val limits = CpuLimits.of(processors)
    private val high = ArrayDeque<WorkTask>()

    /**
     * The background's work, the most urgent first. Models wait apart, so one that has no place does not
     * hold up the work behind it.
     */
    private val background =
        WorkPriority.entries.flatMap { listOf(WaitingWork(it, isModel = false), WaitingWork(it, isModel = true)) }

    private var highRunning = 0
    private var backgroundRunning = 0
    private var modelsRunning = 0

    /** How many callers ask for background work to keep to one task now. */
    var eased = 0

    fun add(task: WorkTask) {
        if (task.isBackground) queueOf(task).tasks.addLast(task) else high.addLast(task)
    }

    fun ended(task: WorkTask) = count(task, change = -1)

    /** Takes out every task that has a place now, and counts it as running. */
    fun takeReady(): List<WorkTask> =
        generateSequence { (nextHigh() ?: nextBackground())?.also { count(it, change = 1) } }.toList()

    /** One thread stays free of it for [WorkPriority.Immediate], and it always has one of its own. */
    private fun nextHigh(): WorkTask? {
        val places = (threads - 1 - backgroundRunning).coerceAtLeast(1)
        return if (highRunning < places) high.removeFirstOrNull() else null
    }

    private fun nextBackground(): WorkTask? {
        val now = if (eased > 0) CpuLimits.Least else limits
        val hasPlace = backgroundRunning < now.background
        val ready =
            background.filter { hasPlace && it.tasks.isNotEmpty() && (!it.isModel || modelsRunning < now.model) }
        val next = ready.firstOrNull { it.passed >= PATIENCE } ?: ready.firstOrNull() ?: return null
        ready.forEach { it.passed++ }
        next.passed = 0
        return next.tasks.removeFirst()
    }

    private fun queueOf(task: WorkTask): WaitingWork =
        background.first { it.priority == task.priority && it.isModel == task.isModel }

    private fun count(
        task: WorkTask,
        change: Int,
    ) {
        if (!task.isBackground) {
            highRunning += change
            return
        }
        backgroundRunning += change
        if (task.isModel) modelsRunning += change
    }

    /** Tasks of one kind and priority, first come, first served; [passed] counts those that went before them. */
    private class WaitingWork(
        val priority: WorkPriority,
        val isModel: Boolean,
    ) {
        val tasks = ArrayDeque<WorkTask>()
        var passed = 0
    }

    private companion object {
        /** How many tasks may go before one that waits, so that a long sync never stops the rest. */
        const val PATIENCE = 8
    }
}
