- Design system, breaking: `BarContext` drops `lead`. The action is always the bold line, over the subtitle.
- Design system: `BarContext.whenTight` takes `BarWords`, two lines to show where the action's label is too
  long for its line.
- Design system: `OtusPalette.surfaceEdge` and `OtusColors.surfaceEdge`, the outline of the control panel and
  the action bar. It shows only in themes whose surfaces look like their page.
- Design system: the action bar's main button and groups have no border, and two avatars in it overlap by
  6 dp instead of 20 dp.
- Design system: the control panel's lower corners are 26 dp, and the points between its pills are round.
- Design system: the app dims behind `ContextMenu`, `OptionsMenu`, `HoldMenu`, and the action bar's menu.
- Design system: place `PanelSheet` inside the content of an `ActionBarHost`, so the bar stays bright above its
  scrim.
- Design system: the selected `ThemeCard` has no check. Its outline marks it, and screen readers still hear it as selected.
