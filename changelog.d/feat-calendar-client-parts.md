- Design system: `ValueButton(value, description, onClick)` is a value that opens a picker.
- Design system: `FormRow`, `FormSwitchRow`, and `FormRowStyle` lay out forms.
- Breaking: `ComposeField` is `FormField` in `shared.forms.elements`. `RecipientLine` and
  `AddressInput` move to `shared.forms.components`, and `RecipientLine` takes `style` and `divided`.
- Breaking: `ComposeTokens` drops `labelWidth`, `labelGap`, `hairlineWidth`, and `recipientGap`.
- Design system: `DetailRows` takes a `density`; regular rows are tall enough for a button.
