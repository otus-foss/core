- Design system: a `ConfirmDialog` with a long title or large text scrolls its title and message, so the
  warning can be read above the buttons.
- Design system: in a sheet, a keyboard's focus and the announced pane title follow the open page, and a
  closed page fades out instead of vanishing.
- Design system: `InputSheet` saves the text that was checked on the tap, not what is typed while it closes.
- Design system: a closing `PanelSheet` takes no tap or key, and one swiped closed folds from where it was
  let go.
- Design system: a `CollapsingTitle` closed to one line keeps its words and its heading for screen readers.
- Design system: a `PanelExpansion` dragged open again while it closes settles where it was opened.
- Design system: `PillRow` and the formatting bar fade their cut side in right-to-left layouts.
- Design system: `dragToSelect` keeps the selection when rows load during the drag.
- Design system: screen readers find a row's swipes beside Select.
- Design system: a `ChoiceSheet` row that is leaving cannot be picked, and a full `OrderedChoiceSheet`
  offers nothing to add.
- Design system: letters on a picked avatar color reach a contrast of 4.5 to 1.
- Design system: an emoji in an avatar badge is no longer cut in half.
- Design system: loading shapes show on the Black theme.
- Design system: an `InfoTip` sheet scrolls text that does not fit.
- Design system: `PullToRefresh` also refreshes on F5, the refresh key, and Ctrl or Command with R, and its
  `EntryRow` and `EventRow` rows offer Refresh to screen readers and switches.
- Design system: a single toast keeps its swipe action for screen readers, an action runs once, and Enter on a
  stacked toast cannot run a covered one.
- Design system: `ToastMessage(fixedDuration = true)` ends a toast on time, for an action that only works that long.
- Design system: `Toast`, `Banner`, `NoticeCard`, and `InfoStrip` honor `UiAction.enabled`.
- Design system: `NoticeCard` and `readableAccent` stay readable in a custom theme with dim text colors.
- Settings: an imported theme this version cannot read keeps the current one and its custom themes.
- Settings: theme copies and new custom themes get names that fit and are not taken.
- Settings: screen readers hear where the colors without a description show.
- Settings: search opens a page that waits on another setting where its disabled row is.
- Settings: `changeGroups` drops doubles within one area only, so an Android and an iOS change both show.
- Contributors: no redirect is followed to another host, GitHub's `Retry-After` is waited out, and nobody is
  counted twice.
- Avatar: `HttpAvatarImageLoader(onlyHost = …)` requests nothing from another host, and initials keep an emoji whole.
- Design system: a time or date sheet that is confirmed while a wheel still spins saves what the wheel shows.
- Design system: a theme's name is no longer clipped on `ThemeCard` at large text sizes.
- Design system: color sliders follow the finger in right-to-left layouts.
- Design system: `ColorSheet` keeps an unfinished color across rotation and saves only a whole hex code.
- Design system: today's date stays readable on the selected day in custom themes.
- Design system: swiped rows follow the finger in right-to-left layouts.
- Design system: a swipe runs even when its row scrolls away, and a `SwipeGroup` runs one swipe at a time.
- Design system: screen readers find the swipes on a row that has no Select.
- Design system: a keyboard stays in the open `Sidebar`, and a slow first swipe opens it.
- iOS: VoiceOver reads HTML mail, sheets dim the page once, and a mail preview keeps its text while an image
  arrives.
