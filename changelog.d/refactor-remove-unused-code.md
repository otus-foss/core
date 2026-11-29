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
  `ControlTokens.progressSize`, and `ControlTokens.progressStroke`. Breaking; see
  docs/removed-apis.md.
- Design system: remove the copy of `FilesPill` in `mail.attachments.elements`, with its
  `filesPillWidth`. Breaking: import `FilesPill` from `mail.attachments.components`.
- Design system: `SidebarDetail` replaces `SidebarCount`, which only forwarded to it, and takes a
  `modifier`. Breaking: call `SidebarDetail(text)` for a sidebar entry's count.
- Design system: breaking: `OnboardingStepBody` drops `body`, which no step passed.
- Breaking: jscontact drops `Card.localized` and `JsContactPatch`, which no app called.
  `Card.localizations` still reads and writes the PatchObjects. See docs/removed-apis.md.
- Breaking: jscontact drops the registry constants that only their own test read:
  `RelationType` except `Colleague` and `Friend`, `GrammaticalGender.Animate`, `Common`,
  `Inanimate`, and `Masculine`, `PhoneticSystem.Jyut` and `Piny`, `NameComponentKind.Separator`,
  `CardKind.Location`, `Device`, and `Application`, and `AddressComponentKind.Direction` and
  `Landmark`. Every value still decodes and encodes; write `RelationType("spouse")` instead.
- Breaking: `ContactCardFilter` keeps only `inAddressBook`, `uid`, and `email`, the conditions
  the apps send. See docs/removed-apis.md.
- jmap: add `JmapRequestBuilder.getFound`, which reads the objects a query finds with a `/get`
  in the same request.
- json-types: add `Instant.toUtcDateSeconds()`, a UTCDate without the fraction of a second.
- Breaking: jmap drops `JmapSort.collation`, `SetError.existingId`, and the `ids` parameter of
  `PushSubscriptionGetMethod`, which no app used. See docs/removed-apis.md.
- Storage: add `InMemoryStringMapStore`, an open `StringMapStore` in memory for previews and tests.
- Avatar: `HttpAvatarImageLoader` is `AutoCloseable`, so `use {}` closes it.
- Avatar: add `JmapConnection.contactPhoto`, which downloads a contact photo's blob as the
  avatar lookup does. Breaking: `DomainIconSource` is gone and `HttpWebsiteIconSource` is internal.
- Breaking: accounts drops `AccountsState.cancelHost`; call `cancelConnect`.
- Breaking: settings drops `dateFormatExample`, which only the Appearance page used.
