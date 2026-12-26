# Removed APIs

Public APIs that no code in Mail or Calendar called, outside their own tests, were removed on
2026-11-06 and 2026-11-07 (decision 3 of the untangle refactor), on 2026-11-29,
2026-12-22, 2026-12-23, 2026-12-24, and 2026-12-26. Each entry names the last commit that has it, on `origin/main` of core unless the entry names another branch. To bring one back, restore its files from that commit with
`git checkout 2b8a290b -- <path>` and its tests with them.

| API | Module | Removed | Last commit with it | What it did |
| --- | --- | --- | --- | --- |
| `GrownCard`, `MailCard` | `designsystem` | 2026-12-26 | `818a88da` on `v1-launch` | A card above a mail's text and the same one grown over the page; `MailDock` is the one card above the action bar, and opens upward. |
| `InviteCard`, `ThreadCard`, `AttachmentCard` | `designsystem` | 2026-12-26 | `818a88da` on `v1-launch` | The opened invitation, messages, and files on cards of their own; `InviteItem(open)`, `ThreadList`, and `AttachmentRows` open inside a `MailDock`. |
| `ReadTokens.itemMargin`, `grownRoom`, `textGapUnderWords`, `textGapUnderCard` | `designsystem` | 2026-12-26 | `818a88da` on `v1-launch` | The room around a card above a mail's text and under one grown over it; `dockRoom` is the least height of a `MailDock`, and `textTop` the room between the header and the text. |
| `SettingSpecRow(density)`, `LocalToggleRowDensity` | `settings`, `designsystem` | 2026-12-24 | `452abf37` on `v1-launch` | Packed rows for the settings under a first-run card; those rows now have the height of every other settings row. |
| `ReadTokens.quoteLineHeight`, `quoteGap` | `designsystem` | 2026-12-24 | `15588bd3` on `v1-launch` | The lines of a quote and the space above it in an HTML mail; `textLineHeight` and `partGap` now hold for a mail's text and its quote alike. |
| `SettingsGroupHeader` | `designsystem` | 2026-12-24 | `cb5e6856` on `feat/v2-contacts-person-sheet` | The heading over the settings search results of one page; each result now names where it is, `SettingsItem.place`. |
| `SignatureTokens.editorRadius` | `designsystem` | 2026-12-24 | `1553a20a` on `v1-launch` | The corners of the box around the signature editor; the signature is written straight on the page. |
| `RuleChip(density, sentence)`, `RuleChipLine.avatar`, `icon`, `FolderOwnerLine(owner)` | `designsystem` | 2026-12-24 | `15588bd3` on `v1-launch` | A rule's chip in three looks with an avatar or an icon; `RuleChip` is the editor's pill now, and `RuleTag` the small one under a folder's name. |
| `RuleChipGroup`, `mutedRule` | `designsystem` | 2026-12-24 | `15588bd3` on `v1-launch` | Several conditions in one outline, and a dimmed rule shown for context; no screen shows either. |
| `PageBackdrop`, `Subpage(backdrop)`, `ThemePhonePanel`, `ThemeSettingsScreen(phonePanel)`, `InboxPhonePanel` | `designsystem`, `settings` | 2026-12-24 | `779ddde9` on `v1-launch` | Ran the theme preview's phone under the page's panel and turned that panel into the phone's; the phone is now a card on the page. |
| `SwatchStack`, `ThemeTokens.stackSwatch`, `stackOverlap` | `designsystem` | 2026-12-24 | `779ddde9` on `v1-launch` | Overlapping dots for a theme's colors on a row; a `SettingPageRow` with a `dot` shows each color. |
| `ValueButton(fill)` | `designsystem` | 2026-12-24 | `779ddde9` on `v1-launch` | A value chip filled with the color it named. A row shows a color as a `dot` now. |
| `ThemePicker(columns)`, `ThemeTokens.sketchHeight`, `previewRowRadius`, `phoneFrame`, `phoneBezel`, `phoneFrameWidth`, `phoneBezelWidth`, `phoneScreenRadius` | `settings`, `designsystem` | 2026-12-24 | `779ddde9` on `v1-launch` | The number of theme cards in a row, which is always three now, and the metal and bezel around the phone. |
| `ContactValueRow` | `designsystem` | 2026-12-24 | `779ddde9` on `v1-launch` | A line of a contact's page with the field's icon before it; a `SettingRow` with a `ValueButton` shows the same line. |
| `FilterPanel`, `FilterPanelTitle`, `FilterPanelFooter`, `FilterResetAction` | `designsystem` | 2026-12-24 | `779ddde9` on `v1-launch` | The filter sheet of Contacts, with Reset and a button that showed the result; Contacts opens a `PanelSheet` out of its control panel, whose choices apply at once. |
| `SignatureTokens.addressLabelMaxWidth` | `designsystem` | 2026-12-24 | `58673141` on `feat/v2-writing-bars` | The most width of the address on the signature page; the pill now takes what the buttons beside it leave. |
| `QuickJump`, `quickViewHeight(modules: Int)`, `QuickViewTokens.moduleHeight`, `tileHeight`, `tileGap`, `tileLabelGap`, `badgeInset`, `JUMP_FADE`, `fileCardWidth`, `fileGap`, `fileEnd`, `fileNameSize`, `fileNameLineHeight`, `FILE_FILL_LIMIT` | `designsystem` | 2026-12-24 | `89744720` on `v1-launch` | A quick view of tiles of one height, with its own row of destinations; `PillRow(inset)` is that row now, and `quickViewHeight` takes the height of each module. |
| `RecipientLine(collapsedAfter)` | `designsystem` | 2026-12-23 | `fb433303` on `v1-launch` | The first people of a long line and "+3 more"; `FoldedRecipients` names everyone a message goes to on one line instead. |
| `ChipStyle`, the first `ChipLook` | `designsystem` | 2026-12-23 | `017136fe` on `v1-launch` | A chip's role and its fill; `Chip` takes the `ChipRole`, and finds its fill from what it lies on. Today's `ChipLook` only says whether a selected chip takes the accent. |
| `FilterRowCard`, `PeopleLine`, `RemovablePersonChip` | `designsystem` | 2026-12-23 | `017136fe` on `v1-launch` | An outlined card around filter rows, and its line of people with a button to add more; `FilterRows` and `FilterCard` replace the card, and `RecipientLine` in the `FormRowStyle.Card` style replaces the line. |
| `LocalEntriesOnRaised` | `designsystem` | 2026-12-23 | `017136fe` on `v1-launch` | Whether a list lies on a raised panel; panels and sheets now say so themselves. |
| `InviteFit` | `designsystem` | 2026-12-23 | `159badd4` on `v1-launch` | How an invitation fits into the day, with the color of the event it names; `InviteContent.fit` is now the text alone. |
| `CompactRowText.marks`, `folders`, `moreFolders`, `quickUse`, `quickUseDescription`, `RowTextPart`, `RowMark.Answered`, `InboxTokens.moreFoldersSize` | `designsystem` | 2026-12-23 | `159badd4` on `v1-launch` | Several marks, two folder icons with "+N", and a shortcut at once in a mail's row, and an arrow before "You"; `CompactRowText.end` is the one mark a row shows. |
| `EventGroup`, `EntryNeighbors`, `entryNeighbors`, `EntryTokens.outline`, `EntrySize.avatarSize`, `EntryTokens.comfortableAvatarSize`, `paddingStart`, `paddingEnd`, `selectionRadius`, `CompactDateSize` | `designsystem` | 2026-12-23 | `159badd4` on `v1-launch` | The cards that entries of a list sat on, joined in groups, and their sizes; an entry's avatar is now `EntryTokens.avatarSize` in both sizes. |
| `ContextLines`, `ContextLine`, `ContextLineText`, `GrownLine` | `designsystem` | 2026-12-23 | `8f54f5c1` on `v1-launch` | One surface of 48 dp lines above a mail's text; `MailItem` on a `MailCard` shows the one that matters most, and `MailWords` the rest. |
| `ShipmentLine`, `InviteLine` (the composable), `AttachmentsLine`, `ThreadList` | `designsystem` | 2026-12-23 | `8f54f5c1` on `v1-launch` | The parcel, invitation, files, and messages as such lines; now `ShipmentItem`, `InviteItem`, `attachmentWord` with `AttachmentCard`, and `ThreadCard`. |
| `Dropdown(unrolls)` | `designsystem` | 2026-12-23 | `fb433303` on `v1-launch` | Showed a dropdown at once instead of unrolling it; only `OptionsMenu` passed it, and it unrolls now. |
| `BarContext.lead` | `designsystem` | 2026-12-23 | `3da08eca` on `v1-launch` | A small line in the label's place, such as "Send to" above "Grace"; the label is now always the bold first line. |
| `ShipmentStrip`, `InviteStrip`, `AlsoInStrip`, `ImageBanner` | `designsystem` | 2026-12-22 | `d500efba` | Cards above the action bar for a parcel, an invitation, a mail's other folders, and its images; `ShipmentLine`, `InviteLine`, and `ContextLine` say the same in a line above the text. |
| `AttachmentStrip`, `FilesPill`, `QuickFiles` | `designsystem` | 2026-12-22 | `d500efba` | A mail's files as a strip above the bar, a pill in the header, and cards in the quick view; `AttachmentsLine` is the one place outside the full details. |
| `TurningPositionStrip`, `TurnDotsPill`, `PositionPage`, `StripPosition`, `PageDots`, `visibleDots`, `TurnProgress.shown`, `PageTokens.dotSize`, `dotGap`, `currentDotWidth`, `swollenDotWidth`, `nearEdgeDot`, `edgeDot`, `DOT_WINDOW` | `designsystem` | 2026-12-22 | `d500efba` | Where a page sits in its conversation, as dots in a strip that followed a swipe; a `ContextLine` says "5 of 6 messages". |
| `Unfold`, `rememberUnfold`, `UnfoldingStripCard`, `LocalStripFramed`, `StripCard(frame)`, `InfoStrip(framed)`, `FirstFit`, `FolderStack`, `Modifier.holdsSpace` | `designsystem` | 2026-12-22 | `d500efba` | A strip that unfolded upward under a finger, and the parts that made room for it. |
| `SheetPull`, `LocalSheetPull` | `designsystem` | 2026-12-22 | `d500efba` | Let a list inside a sheet pull the sheet open; only the unfolded thread strip used it. |
| `ReadTokens` for the image banner, the thumbnails, the slim strip, the turn pill, and the unfolded lists, `StripTokens.chevronEnd` | `designsystem` | 2026-12-22 | `d500efba` | Sizes of the parts above. |
| `BarIconButton(on)`, `ActionBarTokens.onFillSize` | `designsystem` | 2026-12-22 | `d500efba` | A bar toggle's state, drawn as a fill behind its symbol; Mail's zen mode was the only toggle. `BarAction.on` stays for words in the bar, such as Calendar's answers. |
| `mail.attachments.elements.FilesPill`, `filesPillWidth` | `designsystem` | 2026-11-29 | `2c653c67` | An older copy of the files pill and the width it reserved; `mail.attachments.components.FilesPill` is the one apps draw. |
| `SidebarCount` | `designsystem` | 2026-11-29 | `2c653c67` | Forwarded to `SidebarDetail`, which apps now call directly. |
| `InboxTokens.itemGap`, `ControlTokens.progressSize`, `ControlTokens.progressStroke` | `designsystem` | 2026-11-29 | `2c653c67` | Tokens that no code read. |
| `ChangeLogHistorySheet(installedLabel)` | `designsystem` | 2026-11-29 | `2c653c67` | A parameter no caller passed; the divider always reads "Installed". |
| `OnboardingStepBody(body)` | `designsystem` | 2026-11-29 | `2c653c67` | Body text under an onboarding step's title, which no step passed. |
| `OptionsItem.Toggle.detail` | `designsystem` | 2026-11-29 | `2c653c67` | A second line under a toggle in an options menu, which no caller set. |
| `DateChip` | `designsystem` | 2026-11-29 | `2c653c67` | A date pill that showed the full date and time in a dropdown while pressed. |
| `PullToRefresh(enabled)`, `BirthdayPicker(title)`, `AccountGroupRow(detail)` | `designsystem` | 2026-11-29 | `2c653c67` | Parameters no caller passed; each now uses its old default. |
| `SettingRow(title, onClick, description, person)` | `designsystem` | 2026-11-29 | `2c653c67` | A settings row whose description showed a person's avatar before their name. |
| `SettingsSection(avatar)` | `designsystem` | 2026-11-29 | `2c653c67` | An avatar before a settings section's title. |
| `PickMark.atStart` | `designsystem` | 2026-11-29 | `2c653c67` | Put a pick row's radio or checkbox first instead of last. |
| `FilterPanelFooter(counting)` | `designsystem` | 2026-11-29 | `2c653c67` | A progress ring after the apply label while a count loaded. |
| `ColorSheet(footer)`, `FeaturedAvatars(labelLines)`, `ActionButton(contentPadding)`, `rememberImage(maxSize)` | `designsystem` | 2026-11-29 | `2c653c67` | Parameters no caller passed; each now uses its old default. |
| `FolderSettingRow` without `ReorderableScope` | `designsystem` | 2026-11-29 | `2c653c67` | A folder settings row without a drag handle; only a test drew it. |
| `SlidingPositionStrip` | `designsystem` | 2026-11-10 | `67f5ced4` | Slid each page's strip content with the pager; `TurningPositionStrip` keeps the strip still and shows how far a swipe is from turning the page. |
| `com.otusfoss.core.jmap.sharing` (`Principal`, `PrincipalFilter`, `ShareNotification`, `ShareNotificationQuery`, the sharing capabilities) | `jmap` | 2026-11-06 | `2b8a290b` | Read and queried RFC 9670 Principals and ShareNotifications. |
| `JmapCapability.PRINCIPALS`, `JmapCapability.PRINCIPALS_OWNER` | `jmap` | 2026-11-06 | `2b8a290b` | The RFC 9670 capability URIs the sharing package used. |
| `CopyMethod`, `CopyResult` | `jmap` | 2026-11-06 | `2b8a290b` | Sent `Foo/copy` (RFC 8620, section 5.4), with `onSuccessDestroyOriginal`. |
| `AddressBookSetMethod`, `NewAddressBook`, `AddressBookPatch`, `addressBookPatch` | `jmap-contacts` | 2026-11-06 | `2b8a290b` | Created, changed, shared, and destroyed address books (RFC 9610, section 2.3). |
| `contactCardPatch`, `CardPatchProperty` | `jmap-contacts` | 2026-11-06 | `2b8a290b` | Built a ContactCard PatchObject one path at a time; `cardPatch(before, after)` replaces it. |
| `ContactCardSort` | `jmap-contacts` | 2026-11-06 | `2b8a290b` | Built the `ContactCard/query` sorts of RFC 9610, section 3.3.2. |
| `ContactsCapability`, `JmapAccount.contacts` | `jmap-contacts` | 2026-11-06 | `2b8a290b` | Read an account's contacts limits, `maxAddressBooksPerCard` and `mayCreateAddressBook`. |
| `Card.validate`, `JsContactProblem`, the `validation` package | `jscontact` | 2026-11-06 | `2b8a290b` | Reported each RFC 9553 rule a card broke, with its JSON Pointer. |
| `Card.localized`, `JsContactPatch` | `jscontact` | 2026-11-29 | `2c653c67` | Applied a localization PatchObject to a card (RFC 9553, sections 1.4.3 and 2.7.1); Mail keeps `localizations` as data and never showed a localized card. |
| 18 `RelationType` constants, `GrammaticalGender.Animate`, `Common`, `Inanimate`, `Masculine`, `PhoneticSystem.Jyut`, `Piny`, `NameComponentKind.Separator`, `CardKind.Location`, `Device`, `Application`, `AddressComponentKind.Direction`, `Landmark` | `jscontact` | 2026-11-29 | `2c653c67` | Named registered JSContact values (RFC 9553, section 3.7) that only their own test read; the value classes still take any string. |
| `ContactCardFilter.hasMember`, `kind`, `createdBefore`, `createdAfter`, `updatedBefore`, `updatedAfter`, `text`, `name`, `nameGiven`, `nameSurname`, `nameSurname2`, `nickname`, `organization`, `phone`, `onlineService`, `address`, `note` | `jmap-contacts` | 2026-11-29 | `2c653c67` | The other `ContactCard/query` conditions of RFC 9610, section 3.3.1; the apps send only `inAddressBook`, `uid`, and `email`. |
| `JmapSort.collation`, `SetError.existingId`, `PushSubscriptionGetMethod(ids)` | `jmap` | 2026-11-29 | `2c653c67` | Sent an RFC 4790 collation with a sort, read the conflicting id of `alreadyExists`, and fetched chosen push subscriptions. |
| `DomainIconSource` | `avatar` | 2026-11-29 | `2c653c67` | An interface for website icon sources; `HttpWebsiteIconSource` was its only implementation and is now internal. |
| `AccountsState.cancelHost` | `accounts` | 2026-11-29 | `2c653c67` | Forwarded to `cancelConnect`. |
| `dateFormatExample` | `settings` | 2026-11-29 | `2c653c67` | Formatted today in a date format preference; the Appearance page keeps it as a private function. |
| `DateFormatter.formatIsoDate` | `dateformat` | 2026-11-06 | `2b8a290b` | Formatted an ISO date string; `format(LocalDate.parse(text))` does the same. |
| `ContentRow`, `ContentRowText`, `RowLabel` | `designsystem` | 2026-11-06 | `2b8a290b` | An inbox-style row with title, subtitle, trailing text, labels, and selection; Mail draws `CompactContentRow`. |
| `DetailRow` | `designsystem` | 2026-11-06 | `2b8a290b` | A row of caller-supplied details with tree indentation. |
| `ActionRow` | `designsystem` | 2026-11-06 | `2b8a290b` | A titled row with an optional icon, summary, and trailing symbol. |
| `FilterPanelHeader` | `designsystem` | 2026-11-06 | `2b8a290b` | A filter panel's title row, or a back button named after the previous page. |
| `FilterNote` | `designsystem` | 2026-11-06 | `2b8a290b` | A 12 sp `text3` note under a filter page's choices. |
| `SidebarHeading` | `designsystem` | 2026-11-06 | `2b8a290b` | A collapsing caption over a group of sidebar entries. |
| `FolderPickRow` | `designsystem` | 2026-11-06 | `2b8a290b` | A folder name with a checkbox, for picking folders. |
| `ButtonPair(primaryBusy)` | `designsystem` | 2026-11-06 | `2b8a290b` | A progress ring after the primary label. |
| `ChoiceDialog` | `designsystem` | 2026-11-06 | `2b8a290b` | A single-choice popup; `ChoiceSheet` does the same job as a sheet. |
| `symbol_arrow_downward`, `symbol_collapse_content`, `symbol_contact_page`, `symbol_create_new_folder`, `symbol_folder_off`, `symbol_rule_folder`, `symbol_share`, `symbol_speaker_notes_off` | `designsystem` | 2026-11-06 | `2b8a290b` | Material Symbols drawables no code drew. |
| `PanelSearchField`, `SearchHitRow`, `PanelTokens.searchHitHeight`, `PanelTokens.searchHitGap` | `designsystem` | 2026-11-07 | `2b8a290b` | A search field in the control panel and a row for a message it found; Mail's inbox search sheet, their only caller, went with the one search UI. |
| `FilterTokens.pickAvatarSize` | `designsystem` | 2026-11-07 | `2b8a290b` | The 36 dp avatar size of a filter page's people rows. |
| `Spacing.xxs`, `Spacing.m`, `Spacing.xxl` | `designsystem` | 2026-11-07 | `6e4baf53`, the head of core#152, which GitHub keeps as `refs/pull/152/head` | The 2, 8, and 24 dp steps of the spacing scale, which no token used. |
| `ComposeTokens.fromAvatarSize`, `ComposeTokens.fromLabelMaxWidth`, `ComposeTokens.dropdownAvatarSize` | `designsystem` | 2026-11-07 | `a40b2038` | The Send-from pill's avatar and label width and an address dropdown's avatar; `SenderTokens` and `AvatarTokens.menuSize` hold them for every screen that shows a sender. |
| `appearanceIndex`, `appIconIndex` | `settings` | 2026-11-07 | `d98e4a45` | Listed the Appearance page and the App icon row for settings search; `appearanceSections` and `appIconRow` declare them once for the page and search. |
| `AppIconSetting` | `settings` | 2026-11-07 | `d98e4a45` | Drew the App icon row and its sheet; `appIconRow` is the row as a `ChoiceRowSpec`. |
| `FolderGlyphKind`, `FolderGlyph(kind)`, `RowFolderIcon.kind` | `designsystem` | 2026-11-07 | `d98e4a45` | Asked a folder glyph for the inbox symbol; `icon = symbol_inbox` with no color draws the same. |
| `JmapFilter.and`, `JmapFilter.or` | `jmap` | 2026-11-07 | `d98e4a45` | Infix filter operators that kept chains of one operator flat; `allOf` and `anyOf` build the same filters. |
| `DateFormatPreference.fromStorageValue` | `dateformat` | 2026-11-07 | `d98e4a45` | Read a saved date format; `DateFormatSettingsState` reads it, and only a test called this. |
| `QuickPerson`, `QuickViewTokens.personStart`, `personEnd`, `personGap`, `personNameSize`, `personAddressSize` | `designsystem` | 2026-11-07 | `2b8a290b` | A quick view module for one person, such as who sent the open message; the Read view's expanded stop shows the message details instead. |
| `DetailsTable` | `designsystem` | 2026-11-07 | `2b8a290b` | Detail rows on a raised card; the Read view draws `DetailRows` straight on its panel at both stops. |
| `ContactCardPatch`, `CardPatchProperty`, `CardPatchMap`, `CardPatchSet` | `jmap-contacts` | 2026-11-06 | `2b8a290b` | Built a ContactCard PatchObject from typed handles; `cardPatch(before, after)` replaces them. |
| `FilterTokens.chevronSize` | `designsystem` | 2026-12-24 | `7f58c9ad` | The chevron of a filter row; every row that opens something has the same one. |
| `FilterTokens.folderRowHeight` | `designsystem` | 2026-12-24 | `1553a20a` on `v1-launch` | The height of a row in a folder filter; `FilterFolderRow` is as tall as every other pick row. |
| `OptionsItem.Divider` | `designsystem` | 2026-12-24 | `fb433303` on `v1-launch` | Drew a line between groups of options; `OptionsItem.Space` sets them apart with room alone. |
| `DetailRows(divided, density)` | `designsystem` | 2026-12-24 | `89744720` on `v1-launch` | Compact detail rows for a mail's panel, and hairlines between and above rows; Mail draws `MailDetails` since version 2. |
| `MoveTokens`, `IconPill(size)` | `designsystem` | 2026-12-24 | `89744720` on `v1-launch` | The sizes of the 40 dp pills in the Move to sheet, and a size for the round pill beside them; both are as tall as every other pill now. |
| `SummaryCard` | `designsystem` | 2026-12-24 | `89744720` on `v1-launch` | Showed what a sheet acts on, on a raised card; `SummaryRow` shows it flat, with the sheet's inset built in. |
| `SpecificDatePicker` | `designsystem` | 2026-12-23 | `73d17a62` | A wheel picker for one date; `DateSheet` picks it from a month, with `CalendarDates.allowed` for its limits. |
| `GroupRow` | `designsystem` | 2026-12-23 | `73d17a62` | A row of a `RowGroup` card with an icon, a label, and a value; `SheetRow` is the same row across a sheet. |
| `SketchMarker`, `PreviewCard(marker)`, `ActionBarTokens.addSlotSize`, `ActionBarTokens.addSymbolSize` | `designsystem` | 2026-12-24 | `7f58c9ad` on `v1-launch` | Drew a sketch of a page above a bar's preview, and a dashed ring around the bar's empty slot. |
| `ComposeTokens.formatBarHeight`, `ComposeTokens.formatDividerHeight`, `ComposeTokens.guideDash`, `ComposeTokens.quoteRadius` | `designsystem` | 2026-12-23 | `73d17a62` | The formatting row's own height and its divider, the dashes of the image size guides, and the quote chip's corners; the row takes `ActionBarTokens.height`, the guides are solid, and the quote chip takes `ComposeTokens.attachmentRadius`. |
| `InboxTokens.rowPadding`, `InboxTokens.metadataSize`, `ReadTokens.bannerTextSize` | `designsystem` | 2026-12-24 | `779ddde9` | Second names for `PageTokens.textInset` and `TypeScale.label`. |
| `SidebarCardEntry`, `SidebarDivider` | `designsystem` | 2026-12-24 | `779ddde9` | A taller, filled sidebar row for the Inbox, and a line between groups of rows; `SidebarEntry` with a `CountBadge` and a gap do the same without a card. |

`ContactCardFilter` stays: the `avatar` module searches cards with it.
