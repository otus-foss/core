- JMAP calendars: `EventAlert.inDays` says whether an offset is written in days or weeks, and
  `EventAlert.acknowledged` when the alert was last dismissed.
- JMAP calendars: `InvitationFile.saving` with an answer gives an empty patch for a stored event the
  user is no longer invited to, so that event no longer moves to another calendar.
