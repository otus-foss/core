- Settings: `ContributorsScreen` shows everyone who contributed to Otus on GitHub, over a `ContributorsState` that an app
  keeps for as long as it runs. `GitHubContributors` is its `ContributorSource`, and `CONTRIBUTORS_TITLE` names its row.
- Design system: `AvatarBubbles` packs faces of different sizes around the largest one, with `LoadingBubbles` in their
  place while they load and `bubbleSizes` for the size of each.
- Design system: `ArrivingAvatar` fades a picture in over the initials when it arrives.
- Design system: `PersonHeading` also takes an avatar of the caller's own, at `AvatarTokens.sheetSize`.
- Design system: a `SheetFrame` with neither a title nor an action leaves no empty header row below its grab handle.
- Design system: `Modifier.scrollAsPage` scrolls one part of a page that does not scroll itself, up to the page's edges.
- Design system: `openLink` opens a link outside the app and does nothing when no app can. It moves here from Mail.
- Avatars: GIF pictures load, and show their first picture.
