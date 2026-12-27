package com.otusfoss.core.designsystem.shared.dates.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.otusfoss.core.designsystem.shared.controls.elements.UiAction
import com.otusfoss.core.designsystem.shared.overlays.components.SheetFrame
import com.otusfoss.core.designsystem.shared.selection.elements.WheelHold
import kotlinx.datetime.LocalTime
import kotlin.math.abs

/**
 * A sheet that chooses a time of day on two wheels, hours and minutes in five-minute steps. Only times
 * within [allowed] show, such as none before now for a message sent today; a range without a
 * five-minute step, such as 10:01 to 10:04, offers its start alone.
 * An [initial] time between two steps, such as 18:23, adds its minute to every hour, so that
 * confirming gives the same time back and another hour keeps the minute.
 * A wheel with every hour or every step goes round without an end.
 * [title] heads it, and [confirmLabel], at the header's end, runs [onConfirm] with the chosen time.
 */
@Composable
public fun TimeWheelPicker(
    title: String,
    initial: LocalTime,
    allowed: ClosedRange<LocalTime>,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (LocalTime) -> Unit,
) {
    val times = remember(allowed) { pickableTimes(allowed, initial) }
    // Kept as a time of day, not a place in the list, which loses its first times as they pass.
    var chosen by rememberSaveable { mutableIntStateOf(initial.toSecondOfDay()) }
    val hours = times.map { it.hour }.distinct()
    // Read from the state each time: a wheel that Done just stopped has not recomposed the sheet yet.
    val shown = { times.closestTo(LocalTime.fromSecondOfDay(chosen)) }
    val time = shown()
    val minutes = times.filter { it.hour == time.hour }
    val wheels = remember { WheelHold() }
    SheetFrame(title, onDismiss, done = UiAction(confirmLabel) { onConfirm(shown()) }, beforeDone = wheels::settle) {
        DateWheels(wheels) {
            DatePickerColumn(
                "Hour",
                hours.map(::twoDigits),
                hours.indexOf(time.hour),
                // A new hour keeps the minute where that hour allows it, else its nearest one.
                { chosen = LocalTime(hours[it], shown().minute).toSecondOfDay() },
                Modifier.weight(1f),
                loops = hours.size == HOURS,
            )
            DatePickerColumn(
                "Minute",
                minutes.map { twoDigits(it.minute) },
                minutes.indexOf(time),
                { chosen = LocalTime(shown().hour, minutes[it].minute).toSecondOfDay() },
                Modifier.weight(1f),
                loops = minutes.count { it.minute % MINUTE_STEP == 0 } == MINUTES / MINUTE_STEP,
            )
        }
    }
}

/** Every five-minute step within [allowed], from its first step on or after its start. */
internal fun stepTimes(allowed: ClosedRange<LocalTime>): List<LocalTime> {
    val first = (allowed.start.hour * MINUTES + allowed.start.minute + MINUTE_STEP - 1) / MINUTE_STEP * MINUTE_STEP
    val last = allowed.endInclusive.hour * MINUTES + allowed.endInclusive.minute
    return (first..last step MINUTE_STEP).map { LocalTime(it / MINUTES, it % MINUTES) }
}

/**
 * The times [TimeWheelPicker] offers, in order: [stepTimes], or the start of [allowed] when it has
 * none, and the [betweenSteps] times of [initial].
 */
internal fun pickableTimes(
    allowed: ClosedRange<LocalTime>,
    initial: LocalTime,
): List<LocalTime> =
    (stepTimes(allowed).ifEmpty { listOf(allowed.start) } + betweenSteps(allowed, initial))
        .distinct()
        .sorted()

/** [initial]'s minute in each hour of [allowed], when [initial] is allowed and on no step; else nothing. */
private fun betweenSteps(
    allowed: ClosedRange<LocalTime>,
    initial: LocalTime,
): List<LocalTime> {
    if (initial !in allowed || initial.minute % MINUTE_STEP == 0) return emptyList()
    return (0 until HOURS).map { LocalTime(it, initial.minute) }.filter { it in allowed }
}

/** The time nearest [time], the earlier of two that are as near. */
private fun List<LocalTime>.closestTo(time: LocalTime): LocalTime =
    minBy { abs(it.toSecondOfDay() - time.toSecondOfDay()) }

private fun twoDigits(value: Int): String = value.toString().padStart(2, '0')

private const val HOURS = 24
private const val MINUTES = 60
private const val MINUTE_STEP = 5
