# 0025: Dates in mail are read on the device

Status: accepted on 2026-12-21. The user approved the scope, the wording, and the designs of
[mail#28](https://github.com/otus-foss/mail/issues/28) that day. Mail builds it; Core holds the
shared visuals.

Changed by [decision 0026](0026-date-model.md) on 2026-12-23: a model that the user can turn on
judges the days in mail whose words the finder does not know. Everything else here stands.

Points 2 and 5 changed on 2026-12-27. The user asked that Mail shows no date it is unsure about,
while a hunch is enough. Before, every word between a phrase and its date had to be a known one.

## Problem

Much mail matters until a date and not after it: a one-time code, a ticket, a bill, a renewal.
Mail showed all of it by arrival, so a ticket bought in October sat months down the list on the
day of the concert, and an expired code still offered Copy. Nothing in the suite read dates from
mail, and [decision 0021](0021-one-rule-system.md) left "message facts" for later.

A wrong date is worse than none. It can hide that a bill is due, or put advertising at the top of
the inbox. Mail content is also private, so where it is read matters as much as how.

## Decision

1. **The device reads the mail.** A finder in Mail's shared code reads the body the device loads for
   reading. No cloud service or language model takes part, and nothing about a date leaves the
   device, except an event the user saves to their own calendar. Calendar files are parsed by the
   user's own mail server, which holds them anyway and does the same for the invite card.
2. **A hunch or nothing.** A date shows only when all three hold. One that fails any of them does
   not show, and nothing on screen says so.
   - Something says what the date is for: a phrase such as "due on" or "zahlbar bis", a label, a
     sentence, a statement of the whole mail, a calendar file with an event to keep, booking data the
     sender adds for apps (schema.org reservations), or the model of decision 0026. One is enough.
   - The day reads only one way.
   - Neither the mail nor a newer one of the conversation leaves open whether the date still holds.

   A word the finder does not know is no doubt by itself. The sender must pass the same DMARC check
   as parcel tracking. Offers and sales never count.
3. **Every found date names its source.** The user sees the words it came from and can change or
   remove it.
4. **What was found and what the user decided are kept apart.** The finder's record sits in the
   sealed mail cache, one per mail, with the finder's version, so a better finder can read again.
   What the user changed, removed, put away, or saved to a calendar sits in a store of its own. No
   update, reread, or sync writes to that store, and it always wins.
5. **One date counts at a time.** It is the first one still ahead, so a return trip moves on to its
   next leg. A date is over once its day is over. In a conversation, a newer mail speaks for the
   older ones: it replaces their dates of the same kind, and takes them back when it says that the
   visit is off, the bill is paid, or the plan has ended, or when it leaves one of these in doubt.
   An event today or tomorrow that no newer mail speaks for counts before any date on a later day,
   whichever mail of the conversation holds it.
6. **A date changes what a list shows, never where mail is filed.** Mail does not move, delete,
   flag, or mark a message because of a date. A list places mail by date when it loads, not while
   the user looks at it, as decision 0021 asks for everything that sorts.
7. **Dates are not a category.** The Inbox keeps its four categories, and any mail in any of them
   can have a date.
8. **An event goes to the account's own calendar** over JMAP Calendars, as an invitation does. An
   account without a calendar hands the event to the phone's calendar app. Nothing is saved, and no
   reminder is set, before the user asks for it.

## Rejected options

- **A keyword or a mailbox on the server**, so other devices see the date too. It would write what
  the device read back to the server, and other mail apps would show or drop it. Corrections stay on
  the phone they were made on for now.
- **A fifth category**, such as "Time-sensitive". A ticket is still personal mail or an update, and
  mail would leave its category when its date passed.
- **Reading PDFs.** Some railways print the trip only there. #28 allows it only when the user turns
  it on, and it needs a PDF reader on both platforms.
- **Guessing**, such as reading `10/12/2027` by the mail's language, or "in 30 days" by its
  arrival. Both are right often enough to be trusted and wrong often enough to do harm. A one-time
  code's "valid for 10 minutes" is the one duration that counts, since the code works from the
  moment it is sent.
- **Hiding or deleting mail after its date.** The IETF's draft for an `Expires` header leaves that
  to the user as well.

## Consequences

- Decision 0021's `relevantUntil` now has its time source for phone rules: the date that counts.
- A new kind of date needs a phrase, its words in the app, and test mail. It needs no new storage.
- Mail that was never on the device has no date until the device has read it once.
- A second phone finds the same dates but not the corrections made on the first.
