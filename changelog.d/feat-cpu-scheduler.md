- Scheduling: the new `scheduling` module. `CpuScheduler.shared` runs an app's CPU work by `WorkPriority`,
  limits background work and models by the device's processors, and keeps places free for what is on
  screen. `deviceStrain` tells of the battery saver and heat. See docs/scheduling.md.
- JMAP: `JmapClient` takes `cpu`, the `CpuScheduler` that reads the server's answers. Without it they are
  read on the engine's threads, as before.
