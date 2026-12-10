# KING Plus V10.0.186 — Party Mic queue and visit safety

Continues the supplied V10.0.185 archive. No new project; all previous games and visual assets retained.

- Firestore permits reading a missing own seat request document, required for the first request transaction. A modern request includes the active membership session, and a subsequent visit may replace its stale request without rewriting a current one. Closed rooms and seats outside current capacity are rejected.
- Approve/deny dialogs recheck request session and creation timestamp, so an earlier queue item cannot approve or delete a replacement. Approvals also verify the moderator's current visit. Self-seat moves verify the current session rather than UID alone.
- Quick Mic request prefers an unlocked vacant seat; if every vacant seat is locked it can ask the host to approve a locked seat. The server rejects turning on a seat microphone after membership has been removed, while still allowing a user to turn it off.
- Added 17 Java assertions and an emulator scenario covering first request, forged session, stale replacement, invalid seat, closed room and departed-member microphone. Wired both into GitHub verification.

Local results: 265/265 backend tests, 135/135 Java assertions across the seven Party safety suites (17 queue, 26 chat, 18 presence, 17 reaction, 16 seat, 13 music, 28 voice). Existing repository regression script also passed. New emulator file syntax check passed; Firestore Emulator was not run, and rules are not deployed. Android SDK/Gradle and GitHub direct network are unavailable. No APK or two-phone live voice/gift acceptance. No remote writes. Source correctness and unit tests do not establish complete live Party functionality.
