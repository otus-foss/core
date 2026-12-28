- Design system: `MailFolders` takes a null `onFolders`, which leaves the folders without a tap.
- Design system: below room above the page, `HtmlView` keeps what a message positions, such as a fixed box, out of that room.
- Calendars: `CalendarEvent.isSameOccurrence` matches occurrences named in different time zones.
- Calendars: `InvitationFile.cancelled` no longer counts a cancellation older than the stored event.
- Design system: a link that holds neither text nor a picture reaches `HtmlView`'s handlers with a null text.
- Mail: search matches Turkish İ and ı and a sender in any casing, and the attachments filters keep every
  row with a paperclip.
- Mail: a saved view keeps its all folders choice and only the days that both the page and the search keep.
- Mail: a slow server or a burst of mail no longer stops new mail alerts, and the address settings show a
  wildcard's choice where it applies.
- Mail: an invitation sent by somebody other than its organizer, such as a shared calendar, can be answered
  again, and the opened card says which address gets the answer.
- Mail: an email that your server says failed its sender check shows initials instead of that sender's photo
  or icon.
- Mail: with Website icons off, a contact set to show its website's icon no longer loads it; it shows its
  photo or initials, and the avatar editor offers Website icon only where it is in use.
