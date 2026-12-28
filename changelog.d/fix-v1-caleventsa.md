- JMAP calendars: `Calendar.includeInAvailability` says which of a calendar's events count as busy time.
- JMAP calendars: `splitAt` without a rule at the first occurrence left turns the stored event into that
  occurrence. It used to keep the start and title of the series.
- JMAP calendars: moving a series whose rule counts from the end into the next month counts from the start, and
  moving one keeps a start that the rule does not give.
- JMAP calendars: a rule with an empty list does not read, a yearly rule with week numbers and year days takes
  the dates that fit both, and a change to a date with an unreadable override path throws
  `IllegalArgumentException`.
- JMAP: a session or API answer of more than a million values throws `ResponseTooLarge`, and a request under
  way counts against a lowered `maxConcurrentRequests`.
- JMAP: `upload` sends a media type that does not parse as `application/octet-stream`.
- JMAP OAuth: a new connection uses the login as it is saved then, and a refused refresh token is not sent again
  after a restart.
- Avatars: a Website style counts only while the book of its card is writable at the time of the lookup.
- Avatars: `OwnAvatars.cardOf` names the card a save writes, so addresses that share a card keep or change
  their avatar together.
- Avatars: `avatarLetters` takes whole characters, with their accents.
- Avatar UI: `AvatarSheet` keeps choices made while the avatar loads, and saving a shown photo for every
  address gives it to all of them.
- Design system: `GridBlock.busy` says whether a block's time still counts as free for a screen reader.
- Design system: in a `TimeGrid` of several days, blocks that start close after one another stand side by side,
  and a narrow block sets its title closer to its edges.
- Design system: a low `TimeGrid` keeps its hours in sight below many whole-day blocks.
