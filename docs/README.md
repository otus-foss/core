# Otus Core documentation

## Modules

| Module | Artifact | Contents |
| --- | --- | --- |
| [`json-types`](jmap.md) | `com.otusfoss.core:json-types` | RFC 3339 dates and PatchObject paths that JMAP and JSContact share |
| [`storage`](shared-features.md#stored-choices) | `com.otusfoss.core:storage` | Key-value and string-map stores, stored choices, and stored names |
| [`scheduling`](scheduling.md) | `com.otusfoss.core:scheduling` | One scheduler per app for all CPU work, by priority |
| [`jmap`](jmap.md) | `com.otusfoss.core:jmap` | JMAP client (RFC 8620), account lookup, login lifecycle, and protected login storage |
| [`jscontact`](contacts.md) | `com.otusfoss.core:jscontact` | JSContact cards (RFC 9553) |
| [`jmap-contacts`](contacts.md) | `com.otusfoss.core:jmap-contacts` | JMAP for Contacts (RFC 9610) |
| [`jmap-calendars`](calendars.md) | `com.otusfoss.core:jmap-calendars` | JMAP Calendars (IETF draft) |
| [`jmap-push`](push.md) | `com.otusfoss.core:jmap-push` | JMAP push subscriptions |
| [`dateformat`](dateformat.md) | `com.otusfoss.core:dateformat` | Date display, with day, month, and time names |
| [`avatar`](avatar.md) | `com.otusfoss.core:avatar` | Contact photos, website icons, and generated initials |
| [`avatar-ui`](avatar.md#avatar-ui) | `com.otusfoss.core:avatar-ui` | Avatar looks on the design system and the own-avatar editor |
| [`designsystem`](designsystem.md) | `com.otusfoss.core:designsystem` | Theme, elements, and components |
| [`settings`](shared-features.md) | `com.otusfoss.core:settings` | Settings and appearance pages, added in 0.3.0 |
| [`accounts`](shared-features.md) | `com.otusfoss.core:accounts` | JMAP account setup, added in 0.3.0 |

More modules follow as code moves out of the apps. See
[the architecture guide](architecture.md) for the planned modules and extraction order.

## Suite

- [Hosting and CI](hosting.md): GitHub repositories, the workflows and shared actions of all three
  repositories, runners, and packages.
- [Landing pull requests](landing.md): the `ready to land` label, partner pull requests, and setup.
- [Review prompts](reviews/README.md): PR/repository reviews, Neon reviews when PRs become ready or get the `review` label, and daily fixes for Core and Mail.

- [Product goals](suite/product-goals.md): purpose, protocol scope, and current state of both apps.
- [Mail design foundations](suite/mail-design.md): the palette and Figma reference used by both apps.
- [JMAP features in Otus](suite/jmap-features.md): which capabilities and methods the apps use,
  build, plan, or leave out. Read it before designing a screen or setting.
- [Server compatibility](suite/server-compatibility.md): what was tested against which JMAP
  server.
- [Roadmap](https://github.com/otus-foss/mail/issues/9): the v1 JMAP suite and v2 protocol plan.

## Libraries

- [Architecture](architecture.md): module ownership, planned extraction, and dependency rules.
- [JMAP](jmap.md): the `jmap` module's API, security rules, protocol coverage, and checks.
- [Contacts](contacts.md): the `jscontact` and `jmap-contacts` modules for JSContact cards and
  JMAP for Contacts, with their RFC coverage.
- [Calendars](calendars.md): the `jmap-calendars` module's types and edits, and what Stalwart does.
- [Push subscriptions](push.md): the `jmap-push` module that keeps JMAP push subscriptions current.
- [Recurring events](recurrence.md): how `jmap-calendars` expands a series, and what each edit does.
- [Scheduling](scheduling.md): how the apps share the processor between what the user sees and the rest.
- [Date formatting](dateformat.md): the `dateformat` module's choices, names, and API.
- [Avatars](avatar.md): the `avatar` and `avatar-ui` modules: lookup order, caching, privacy
  limits, and the own-avatar editor.
- [Shared features](shared-features.md): settings, stored choices, and JMAP account setup.
- [Removed APIs](removed-apis.md): public APIs removed for having no caller, and the commit to
  restore each from.
- [Design system](designsystem.md): the `designsystem` module's contents, resources, and tests.
- [Symbols](symbols.md): how to generate the symbol drawables, and the rules for drawing them.
- [UI package migration](ui-package-migration.md): the domain layout and declaration moves in 0.10.0.
- [Using Core from an app](consuming.md): how Mail and Calendar build Core from source.
- [Releasing](releasing.md): versions and the changelog.
- [Quality gate](quality.md): commands, convention plugins, shared tools, and checks for all three
  repositories.

## Decisions

- [0001: File-length exceptions](decisions/0001-file-length-exceptions.md)
- [0002: Gradle quality commands without npm](decisions/0002-gradle-quality-entry-points.md)
- [0003: Portable Compose imports](decisions/0003-portable-compose-imports.md)
- [0004: Commit messages](decisions/0004-commit-messages.md)
- [0005: Shared libraries in core](decisions/0005-shared-library-repository.md)
- [0006: Warnings in the design system's iOS metadata](decisions/0006-native-metadata-warnings.md)

- [0007: Shared feature modules](decisions/0007-shared-feature-modules.md)
- [0008: Central UI ownership](decisions/0008-central-ui-ownership.md)
- [0009: Forgejo primary Git host](decisions/0009-forgejo-primary.md), replaced by 0012
- [0011: Complete library publication from Linux](decisions/0011-linux-library-publication.md)
- [0012: GitHub as the primary host again](decisions/0012-github-primary.md)
- [0013: Local hooks as the quality gate](decisions/0013-local-quality-gate.md)
- [0014: User themes and accent colors](decisions/0014-user-themes.md)
- [0015: Push notifications without an Otus server](decisions/0015-push-notifications.md)
- [0016: JMAP contacts modules](decisions/0016-contacts-modules.md)
- [0017: Apple push through an APNs bridge](decisions/0017-apple-push.md)
- [0018: UI domain packages](decisions/0018-ui-domain-packages.md)
- [0019: Landing partner pull requests together](decisions/0019-linked-landing.md), proposed
- [0020: Core publishes no artifacts](decisions/0020-no-library-publishing.md)
- [0021: One rule system for filing, notifications, and categories](decisions/0021-one-rule-system.md), proposed
- [0022: The Calendar client on shared foundations](decisions/0022-calendar-client.md), proposed
- [0023: Each app can copy a sign-in from the other](decisions/0023-copy-sign-in.md)
- [0024: Sign-in with a provider, and how its tokens are kept and renewed](decisions/0024-provider-sign-in.md)
- [0025: Dates in mail are read on the device](decisions/0025-dates-in-mail.md)
- [0026: An optional model finds more dates in mail](decisions/0026-date-model.md)

Decisions 0001 to 0004 were made in the app repositories and apply to every Otus repository.
