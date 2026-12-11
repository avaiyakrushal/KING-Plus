# V10.0.202 — Party gift selection and reaction CI repair

- V201 CI failed because an existing regression check parsed the removed batch commit string. Updated it to require the atomic transaction, current-session validation and the original confirmation/failure behavior; no test was disabled.
- Gift quantity selections are scoped to the original gift picker, gift index and room visit. Stale selection dialogs cannot mutate a different picker.
- Gift send requires a live picker, valid index, online connection and a verified recipient session before invoking the existing payment/free gift path.
- Preserve gift-grid scroll position when selecting an item, without affecting a replacement picker.
- Existing catalog, pricing, mic consent and backend billing unchanged. Physical device and deployment tests remain required.
