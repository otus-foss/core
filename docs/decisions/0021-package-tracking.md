# 0021: Package tracking found on the device

## Status

Proposed on 2026-11-30. Nothing is built yet. Work is tracked in
[Mail #426](https://github.com/otus-foss/mail/issues/426).

## Context

Gmail shows a card on shipping mail with the carrier, tracking number, and delivery status, and
keeps the status current after the mail arrives. It does this in three layers:

1. **Finding the shipment.** Many shops and carriers embed schema.org `ParcelDelivery` and `Order`
   data in the HTML body, as JSON-LD or microdata. Google also keeps templates for known senders
   and uses machine learning for the rest.
2. **Following the status.** Google asks carriers for updates on its own, through carrier
   agreements and aggregators, so the card changes without new mail.
3. **Showing it.** A card in the message, a badge in the list, and a purchases view.

Otus Mail talks only to the user's JMAP server, and
[decision 0015](0015-push-notifications.md) keeps Otus from running a server of its own. Mail
already reads bodies on the device to find sign-in codes (Mail's
[one-time codes](https://github.com/otus-foss/mail/blob/main/docs/codes.md)), where a wrong code
is treated as worse than none.

Layer 1 can run entirely on the device. Layer 2 cannot: carriers each have their own API, keys,
and terms, and many have none for the public. Paid aggregators such as AfterShip, 17TRACK, or
Ship24 cover many carriers but need an API key, so they need a server, and every tracking number
would leave the device for a third party.

## Decision

Mail finds shipments on the device and links to the carrier's own tracking page. It does not
fetch delivery status.

- **Structured data first.** Read schema.org `ParcelDelivery` (and the `Order` around it) from
  the HTML body: carrier, tracking number, tracking URL, expected arrival, and items when present.
- **Patterns second.** For mail without structured data, look for tracking numbers by carrier
  format (UPS `1Z…`, UPU S10 `XX123456789CH`, DHL, FedEx, Swiss Post, and others) and keep only
  those whose check digit is valid. As with one-time codes, show a number only when the mail
  names a shipment nearby, and show nothing when unsure.
- **Display.** A strip in the Read view with the carrier, the number, **Copy**, and **Track**,
  which opens the carrier's page in the browser. A small badge in the message list may follow.
- **No status fetching.** Mail sends tracking numbers nowhere. The user's browser contacts the
  carrier only when they tap **Track**.

Live status, a purchases view, and grouping several mails into one order are left for later
decisions.

## Consequences

- Works with every JMAP server and needs no backend, account, or key. Tracking numbers stay on
  the device, matching decision 0015.
- Mail without structured data or a known number format gets no strip. Coverage grows by adding
  carrier formats, each with tests.
- The card does not change on its own. The user sees the latest status by tapping **Track** or
  when the shop sends another mail.
- Live status later needs a new decision covering an opt-in setting, who runs the server that
  holds the aggregator key (perhaps beside Mail's optional APNs bridge,
  [decision 0017](0017-apple-push.md)), and what the user is told about tracking numbers leaving
  the device.
