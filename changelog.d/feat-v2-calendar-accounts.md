- Accounts, breaking: `AccountSetupScreen` lists the accounts, then "Address avatars" with a row for each address.
  `avatarEditor` gets a list of accounts, all of them with a null address to change every avatar at once, and
  `avatarsNote` replaces `avatarsInfo`.
- Accounts, breaking: `ConnectedAccountRow(account, avatar, onRemove)` shows one account without its addresses, and
  `AccountAvatars` has `kind(account, email)`, such as "Letters" or "Photo".
- Accounts: a sign-in that failed says why in red under the password. When the server hands the sign-in to another
  host, the main button asks to trust it. Changing a field takes back the question.
- Avatars, breaking: `OwnAvatarEditor` takes the accounts it edits. `OwnAvatarsState.kind(account, email)` names the
  kind of an avatar.
- Design system, breaking: `OnboardingTokens` has one `titleSize` and `titleLineHeight` for the first, last, and
  other steps instead of `heroTitleSize` and `stepTitleSize`, and `StepProgress` has no side padding of its own.
- Design system: `OnboardingAnswers`, the lines of a first run's last step that say what each step was answered with.
- Design system: `Modifier.wideButtonSize()` for a button at the bottom of a page or a form.
- Design system: `ProblemNote`, why something on a page did not work, in red.
- Design system: `SettingRow` takes `names`, for a row whose title is a name.
- Design system: `PageTokens.CENTER_BIAS`, where a message or a picture alone on a page rests.
- Design system: `NotificationStack` has no card around it. The label over a text field is 20 dp tall.
