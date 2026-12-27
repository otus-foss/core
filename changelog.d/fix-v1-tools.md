- Design system: Mail's Accent app icon and its preview use the Otus Blue of the accent preset.
- JMAP push: `PushSubscriptions.receive` returns false for a verification of no current subscription.
- JMAP push: `PushSubscriptions` takes `deviceClientId` as a function of the login id, so each login's server
  gets its own, and `formerDeviceClientId`, whose subscriptions it replaces.
