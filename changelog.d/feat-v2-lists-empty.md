- Design system: the button of an `EmptyState` is `bgLight`, like the other buttons in rows and banners.
- Design system: `Banner` is a 52 dp pill with `text1` text and filled buttons. The Unsubscribe button of
  `SubscriptionEntry` has the same fill.
- Design system: `FolderColorNudge` has a `body` size title and spreads its colors over the card.
- Design system, breaking: `InboxTokens.rowPadding` and `metadataSize`, `ReadTokens.bannerTextSize`, and
  `NudgeTokens.paddingVertical`, `paddingHorizontal`, `textSize`, and `lineHeight` are gone. Use `PageTokens.textInset`,
  `TypeScale.label`, `NudgeTokens.padding`, and `EntryTokens`.
