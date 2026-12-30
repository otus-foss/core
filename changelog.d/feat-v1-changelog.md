- Settings: `ChangelogScreen` lists every change in an app from the text file it carries, one day after another.
- Settings: `ChangeGroup` and `changeGroups` group commit titles by area, and `changelogDays` reads the changelog file.
  `sections()` gives the groups to the design system's change lists.
- Settings: `SettingsIndexScope.page` takes `startsGroup`, which sets a page apart on the settings home.
- Design system: `ListSubpage`, a `Subpage` whose rows are a lazy list, with `LoadingRows` until they are there.
- Design system: `LazyListScope.changeLog` shows releases as rows of a page's list.
- Design system: `Modifier.settingGroupGap` sets a settings row apart from the ones above it.
- Date format: `formatLongDay` takes `withWeekday`, to leave the weekday out.
- Tools: `app_changelog.py` writes the changelog file an app carries.
