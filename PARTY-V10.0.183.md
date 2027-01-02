# KING Plus V10.0.183 — Party reaction and gift lifecycle

Continues V10.0.182; no new project. Existing Firebase rules, game logic, Home, Me, music, voice policy and all artwork unchanged.

- Server-acknowledged emoji send and server listener share the exact event document ID; a visible animation is recorded once, and the sender can also recover its own recent event from the server. No cached or pending-write event is played by the listener.
- Reactions use the sender's seat avatar when laid out; unseated members' reactions use a bounded stage fallback. Reactions are clamped on both axes and are not marked displayed when the stage is hidden or has no dimensions. This fallback is a design decision for audience reactions, not a verified UI match.
- Gift recipient choice is bound to its opening sheet and active visit, and rechecks the current roster. Old room pickers are dismissed on room entry. Late free-gift callbacks cannot clear a new room's pending gift state; a new room resets its own pending state.
- Gift animation slot handling checks the original attached stage before completing; failed construction only releases a slot it actually acquired. Memory trimming unmarks unfinished received gifts for later recovery, without falsely acknowledging them.

Local verification: 265/265 backend tests; 17 reaction policy assertions; 16 seat, 13 music, 28 voice assertions; gift receipt and filter Java policy suites; 23 source check scripts (all 22 configured CI source scripts plus Party live events check). CI includes the new pure Java reaction tests. These checks do not prove Android UI rendering, realtime voice, Firebase deployment or full Party completion.

Android SDK/Gradle and emulator dependencies are unavailable here. No APK built, no Firebase deployment or two-device live tests, no remote GitHub push (remote source previously verified older than this archive). Production readiness remains unverified.
