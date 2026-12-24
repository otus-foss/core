- Design system: `ActionBarHost` fades its page out behind the bar. `ActionBarHost(fades = false)`
  leaves that to the page, which then places a `BarFade` under a control panel that grows to the bar.
- Design system, breaking: the bottom padding of an `ActionBarHost` includes the fade above the bar.
  Read how high the bar itself reaches from `PaddingValues.barReach()`.
