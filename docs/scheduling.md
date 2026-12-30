# Scheduling CPU work

`scheduling` shares the processor between everything an app computes, so what the user sees goes first.
Each app process has one scheduler, `CpuScheduler.shared`. It covers the processor only: files, the
database, and the network stay on `Dispatchers.IO` or the HTTP engine.

## Use

```kotlin
withContext(CpuScheduler.shared.on(WorkPriority.High)) { rows.map(::read) }
withContext(CpuScheduler.shared.model()) { judge.judge(mail) }
withContext(CpuScheduler.shared.inherited(WorkPriority.High)) { json.decode() }
```

| Priority | For |
| --- | --- |
| `Immediate` | what the user just opened and looks at |
| `High` | what a list or page on screen waits for |
| `Normal` | work of a sync that nothing on screen waits for |
| `Low` | work done ahead, such as finding dates, indexing, and prefetching |
| `Idle` | upkeep that can wait for anything else |

Pick the priority by who waits, not by what the work is. Classifying mail is `High` when a list shows it
only afterwards.

- `on` runs plain work.
- `model` runs one inference on one thread. An inference of any priority counts against the limit for
  models and against the one for all background work. `model(WorkPriority.High)`, for a mail on
  screen, only goes before the other background work.
- `inherited` is for shared steps such as decoding and opening sealed text. They keep the priority of a
  caller that already runs here, and take the given one otherwise, such as from the main thread.
- `eased` and `easedWhile` keep background work to one task at a time, for a scroll. Each app also passes
  `deviceStrain`, which is true with the battery saver on or once the device is hot: from
  `THERMAL_STATUS_MODERATE` on Android 10 and newer, and from the serious thermal state on iOS.

## Limits

`Normal`, `Low`, `Idle`, and every model are background work.

| Processors | Background tasks at once | Of those, models |
| --- | --- | --- |
| up to 4 | 1 | 1 |
| 5 to 6 | 2 | 1 |
| 7 to 8 | 3 | 2 |
| 9 or more | 4 | 2 |

`Immediate` never waits in line. `High` leaves one thread free for it, and always has a place of its own,
whatever the background does. Tasks of one priority run in the order they came. After eight tasks went
before one that could have run, that one is next, so a long sync never stops the rest.

## How it works

The scheduler hands out dispatchers, not permits. A task has a place only while its code runs on a
thread. At each suspension it gives the place up, and lines up again afterwards.

- Work that calls other work here cannot deadlock, since a caller that waits holds no place.
- Cancelled work leaves no place behind. A cancelled task still in line takes its turn, but its code does
  not run.
- The scheduler has no threads of its own. It uses those of `Dispatchers.Default`.

## What it does not do

- It never interrupts a running task. Long work calls `yield` between its steps. One inference cannot, so
  on a device with one background place, other background work waits until it is done.
- It cannot refuse work, because a dispatcher has to run what it gets. A caller that splits work into
  parts limits how many it starts.
- It does not count work that runs elsewhere, such as on `Dispatchers.Default` directly or in a WebView.
- UI state stays on the main thread. Compute here, then set the state there.

## Tests

A test makes its own `CpuScheduler(processors, threads)`. `CpuSchedulerTest` holds its threads still to
check the order and the limits, and `CpuSchedulerThreadsTest` runs it on real ones. A class that takes a
`CoroutineContext` for its work gets the test's dispatcher instead, so virtual time still works.
