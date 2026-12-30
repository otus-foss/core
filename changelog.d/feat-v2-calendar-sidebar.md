- Design system: the sidebar is 340 dp wide with round corners at its open side instead of a line. Its rows are
  48 dp tall with 22 dp icons, and names and counts that do not fit fade out.
- Design system: `SidebarCaption`, a quiet caption over a group of sidebar rows, such as an account's name.
- Design system, breaking: `SidebarCardEntry` no longer takes `badge` and `density`. Use a `SidebarEntry` with a
  `CountBadge` at its end for a destination that waits for the user.
- Design system: `ChoiceRow` takes `avatars`, the accounts an option stands for, side by side before its label.
- Design system: `sheetFieldInset`, the room around a filled field in a sheet. `InputSheet` uses it.
- Design system: a `SectionCaption` is 14 sp and bold.
