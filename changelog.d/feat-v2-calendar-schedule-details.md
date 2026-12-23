- Design system: folder and calendar colors take the version 2 values. Stored names stay the same.
- Design system, breaking: `PanelTokens.handlePadding` is gone. Use `PanelTokens.handleRoom` for the height the
  grab handle takes in a panel, or `handleTop` and `handleBottom`.
- Design system: menus are `bgLight` without an outline, with 48 dp rows and a gap instead of a line between groups.
- Design system: the action bar keeps 12 dp from the screen's sides, `ActionBarTokens.barSide`. Its label is 16 sp and
  its symbols are 22 dp.
- Design system: `PageTokens.floatInset`, the inset of what floats over a page.
- Design system: `PreviewOverlay` and `HeldRow` dim the page once on Android, no longer twice.
- Design system: event blocks and event rows take the version 2 line heights, and blocks a lighter tint in light themes.
