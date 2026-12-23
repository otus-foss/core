- Accounts: `AccountSetupScreen(removalLoss = ...)`, what removing an account would lose, which the
  question before it says in place of its usual text.
- Design system: `RecipientLine(focus = ...)` moves the cursor to a line's field. A line that holds
  text or that the user typed in stays unfolded, and only leaving a field commits its text.
- Design system: `RichText.text` keeps line breaks and list markers.
- Design system: `HtmlView` keeps the room above and below a page it shrinks to fit, breaks long
  words in links instead of widening the page, and keeps the words of wide tables whole.
- Design system: `HtmlView` with `loadRemote` asks for `http:` images over `https:`.
- Design system: a grown panel taller than its room scrolls its quick view and details as one, and
  stops at the height its content has once the panel arrives.
- Design system: the action bar of a page that covers another stays in front when the covered page
  shows a new bar.
- Design system: `OnboardingStepBody` scrolls its footer with the content on a step shorter than
  `OnboardingTokens.pinnedFooterFrom`.
- Design system: the inbox row's shortcut chip grows with the text size.
