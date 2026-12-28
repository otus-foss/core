# Product goals

## Vision

Otus is a universal JMAP mobile app suite for mail and calendar, using JMAP Contacts across both apps. The goal is a consistent experience that connects to compatible providers through JMAP instead of being tied to one vendor's private API.

The suite contains two independently distributed apps:

- **Otus Mail**: the mail experience.
- **Otus Calendar**: the calendar experience.

“Universal client” is currently interpreted as provider independence and a coherent suite across these two apps, not a decision to merge them into one application. Both target Android and iOS using Kotlin Multiplatform and Compose Multiplatform.

## Platform priority

Android is the primary platform. Prioritize Android UX, device testing, performance, and release readiness. Preserve portable Kotlin boundaries and the iOS target; iOS remains a secondary platform.

## Protocol scope

JMAP is the intended protocol foundation for:

- Mail accounts, mailboxes, messages, and mail operations.
- Calendars, events, and calendar operations.
- Contacts used by the suite, including recipient and attendee selection.

Contacts are a shared suite capability; a third standalone Contacts app has not been requested. Mail
edits and syncs contacts, and Calendar reads them to find people to invite.

Discover and respect the capabilities each account and server provides. Missing calendar or contacts capabilities must be handled explicitly rather than treated as universal server support. Select and document supported specification versions and interoperability targets before implementing each protocol area.

## Shared foundations

Aim to reuse account handling, JMAP transport, contact models, and appropriate UI components while preserving independent app repositories and releases. Mail-specific workflows belong in Mail; calendar-specific workflows belong in Calendar.

Shared libraries live in core as `com.otusfoss.core:<module>` modules. Both apps build them from an
core checkout as a composite build and pin no version.
Shared runtime account data and credentials still require an explicit platform design;
library reuse alone does not provide them. See decision 0005.

## Current state

Otus Mail connects JMAP accounts with a password, or on Android with a provider's sign-in. It keeps
a cache on the device and reads what changed, searches on the server, writes and sends mail, edits
contacts, manages folders and Sieve rules, answers invitations, and saves dates found in mail as
calendar events. Otus Calendar signs in with a password, keeps calendars and events on the device,
and sends changes from a queue. Both apps build their account setup, sidebar, settings parts,
avatars, and design system from Core. No sample mail is shipped. Each feature is described in
[Mail's guides](https://github.com/otus-foss/mail/tree/main/docs) and
[Calendar's guides](https://github.com/otus-foss/calendar/tree/main/docs).

Mail colors are supplied in [mail design foundations](mail-design.md). That palette is the default theme; users can pick Ink, Light, or Black, any accent, and make custom themes (decision 0014). text-1 is the default text color. Detailed interaction designs remain open.

Core's `dateformat` and `settings` provide date-format choices, locale-aware formatting, and
app-private preference storage. Mail's Settings › Appearance page lets users choose the saved date
format. See the
[Mail guide](https://github.com/otus-foss/mail/blob/main/docs/date-formatting.md).

## Decisions to resolve as implementation starts

- Initial provider/server compatibility targets and supported JMAP capabilities.
- Authentication and account experience across the two apps.
- Local persistence, offline behavior, and synchronization strategy.
- Contact management scope and calendar-specific design tokens.
