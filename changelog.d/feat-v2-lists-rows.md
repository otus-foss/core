- Design system, breaking: mails, contacts, subscriptions, and invitations in a list have no card. They lie flat on the
  page, and a selected one fills with `selectedFill`. `CompactContentRow`, `ContactRow`, `SubscriptionEntry`, and
  `InvitationEntry` no longer take `neighbors`. Remove the argument.
- Design system, breaking: `EventGroup`, `EntryNeighbors`, `entryNeighbors`, and `EntryTokens.outline` are gone, since
  no entry has a card. Put entries in a `Column` with `EntryTokens.gap` between them.
- Design system, breaking: a mail's row ends in one thing. `CompactRowText.end` takes a `RowEnd`: a `Mark`, a
  `Folder`, or a `QuickUse`. It replaces `marks`, `folders`, `moreFolders`, `quickUse`, and `quickUseDescription`.
- Design system, breaking: a `RowLine` is a text with an optional icon before it. `RowTextPart` and
  `RowMark.Answered` are gone.
- Design system, breaking: avatars in lists are `EntryTokens.avatarSize`, now 44 dp, at every `EntrySize`.
  `EntrySize.avatarSize` and `EntryTokens.comfortableAvatarSize` are gone.
- Design system: `CountPill` and `MailboxQuickUse` are filled instead of outlined.
- Design system: a swiped row takes the page's color and rounds the corners on the side it uncovers.
- Design system, breaking: `InboxTokens.lineGap`, `compactTitleSize`, `compactTitleLineHeight`, `compactLineSize`, and
  `compactLineHeight` are now `EntryTokens.lineGap`, `titleSize`, `titleLineHeight`, `detailSize`, and
  `detailLineHeight`.
- Design system: a `PersonBadge` shows the first of the initials, at 11 sp.
- Design system, breaking: `LocalEntriesOnRaised` moved to `theme.colors`, since avatars read it too.
