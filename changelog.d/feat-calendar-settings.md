- Design system: `SidebarHeader` takes a null `onPick` when there is nothing to pick, and then
  has no unfold button.
- Design system: long names in `SidebarHeader`, `SectionCaption`, `ScopeRow`, `ValueButton`, and a
  one-line `PanelTitle` fade out instead of ending in an ellipsis.
- Design system: add `ToggleSwitchButton`, a switch with a touch target and label of its own for a
  row that opens a page when tapped.
- Design system: `EmptyState` works inside a page that scrolls, where it used to crash.
- Design system: rows under `DependentSettings` dim their title and value on a page too.
