# KING Plus V10.0.182 — Party seat and visit safety

Continues uploaded V10.0.181. The 20 games, Home, ME, GIF assets, Firebase rules and signing config are unchanged.

- Empty and occupied seat menus, delayed Kick confirmation and Kick/Ban reason dialogs are bound to the current room visit; seat-specific menus also verify the current occupant. Delayed seat mute/remove callbacks cannot announce success in a newer room visit.
- Empty seat lock/unlock now uses the existing transaction-based lock operation and the desired lock state captured when the menu opened.
- Own microphone action from the moderator's occupied-seat menu follows the existing consent-aware toggle path instead of only updating Firestore.
- Room exit reads all 13 bounded seats inside one transaction, checking exact member visit/device ownership before releasing the seats and membership. The previous own-seat query is a best-effort fallback if full-roster reads fail. Offline exit or revoked access still cannot guarantee immediate cleanup.
- Added 16 executable Java policy assertions to CI and updated the existing Firestore room-exit regression to cover multiple held seats. The latter has not run on an emulator in this environment.

Local checks: 265/265 backend tests, 16/16 seat safety assertions, 13/13 music assertions, 28/28 voice policy assertions, six existing source-check scripts passed; updated emulator test parses with node --check.

Not verified: Android compilation, APK install, Firebase emulator/deployment, real two-phone voice/chat/music/gift/seat behavior or UI. No GitHub push: the remote version was previously verified to be older than the source archive; do not overwrite it with partial files. No claim of 100% completion.
