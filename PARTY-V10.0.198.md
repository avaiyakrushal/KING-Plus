# V10.0.198 — Royal Party controls and live identity

- Add server-confirmed live role/medal observers with capped subscriptions and cleanup on room exit. Admitted non-banned members may read a current member's role document, not list roles or grant admin.
- Restore usable Host Console in compact layout; explicit lock/kick controls in room menu; actual audio toggle, recharge/events shortcuts, dynamic send button and readable mic.
- Update compact footer regression assertions and add permission test cases. Previous V197 failed old layout assertion, V195/V196 were cancelled. No manual APK build requested; automatic CI may run on push. Real-device testing and rules deployment pending.
