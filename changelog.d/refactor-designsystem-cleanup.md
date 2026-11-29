- Design system: `FolderSettingRow` is only a `ReorderableScope` extension now, with its drag
  handle. Breaking: the overload without a handle is gone; see docs/removed-apis.md.
- Design system: `OptionsItem.Toggle` drops its `detail`, which no caller set, and the
  constructor that left it out; callers keep the same four arguments.
- Design system: remove parameters only tests or no one passed: `SettingRow(person)` with its
  overload, `SettingsSection(avatar)`, `PickMark.atStart`, `FilterPanelFooter(counting)`,
  `ColorSheet(footer)`, `FeaturedAvatars(labelLines)`, `ActionButton(contentPadding)`, and
  `rememberImage(maxSize)`. Breaking; see docs/removed-apis.md.
- Design system: `ChangeLogHistorySheet` drops `installedLabel`, which no caller passed, and
  always labels the divider "Installed". Breaking; see docs/removed-apis.md.
- Design system: remove `DateChip`, which no app drew, and the parameters no caller passed:
  `PullToRefresh(enabled)`, `BirthdayPicker(title)`, and `AccountGroupRow(detail)`. Breaking; see
  docs/removed-apis.md.
- Design system: remove the tokens nothing reads, `InboxTokens.itemGap`,
  `CalendarTokens.rangeCalendarHeight`, `ControlTokens.progressSize`, and
  `ControlTokens.progressStroke`. Breaking; see docs/removed-apis.md.
- Design system: `SidebarDetail` replaces `SidebarCount`, which only forwarded to it, and takes a
  `modifier`. Breaking: call `SidebarDetail(text)` for a sidebar entry's count.
- Design system: breaking: `OnboardingStepBody` drops `body`, which no step passed.
