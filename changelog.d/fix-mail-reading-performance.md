- Design system: `ContextLines` and `ContextLine`, the one surface of 48 dp lines above a mail's
  text, `ContextLineText` for text under an open line, and `GrownLine`, a line grown over the page.
  `ShipmentLine`, `InviteLine`, and `AttachmentsLine` are its parcel, invitation, and files.
- Design system: `CollapsingTitle`, a panel title that closes to one fading line.
- Design system: `PanelMotion` takes `keepsAction`, which moves the trailing action into the header
  row once the pills are gone. Breaking: it comes before `expanded`, so pass `expanded` by name or as
  the trailing lambda.
- Design system: `EdgeFade` and `PageTokens.edgeFade`, the fade of a page under its bars.
- Design system: `HtmlScroll` reads and drives the scroll of an `HtmlView`, and `HtmlView` takes
  `maxTop`, the most room its top inset can grow to without loading the page again.
- Design system: `InviteContent` takes `detail`, the few words at the end of an invitation's line.
- Design system: breaking: `ThreadList` takes only its entries, the current one, and `onSelect`. It
  has no header and no height limit of its own.
- Design system: breaking: the strips above the action bar, their unfolding, their page dots, and the
  files pill are gone, with the fill of `BarIconButton(on)`. See docs/removed-apis.md.
- Avatar: `AvatarService` looks up at most two contacts at once for each account, and
  `JmapContactAvatarSource` reads the address books once a minute instead of once per sender.
  `JmapContactAvatarSource` takes a `timeSource`.
- JMAP: `JmapConnection` sends no more requests at once than the server's `maxConcurrentRequests`,
  which `JmapSession` now reads. The others wait their turn instead of being refused.
- Storage: `KeystoreTextCipher` keeps one cipher per thread for text, so opening a list of saved
  texts no longer looks the cipher up for each one.
- JMAP: requests are written and answers decoded on the HTTP engine's threads, not the caller's, so a
  long list or message no longer holds up the UI thread.
- Accounts: `AccountsState` shows saved accounts before their servers answer, through the new
  `AccountRepository.savedAccounts`. Such an account has `addressesMissing` until its addresses come.
- Avatar: `AvatarService.saved` returns whether the avatar changed, and writes nothing when it did not.
