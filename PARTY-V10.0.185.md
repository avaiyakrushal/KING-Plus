# KING Plus V10.0.185 — Party chat and gift-wall visit safety

Continues the exact supplied V10.0.184 archive. No replacement app. Existing games, Home, ME, mic, music, GIF emoji and gifts preserved.

- Room chat sends use an atomic Firestore transaction that checks room open state and exact member UID/session before writing. Offline transactions fail rather than enqueueing a stale write. This is a client transaction guard, not proof that all custom clients enforce session checks.
- Firestore rules reject new room messages in closed rooms. Added before/after close emulator assertions; emulator execution remains outstanding.
- Failed chat sends can recover the latest unchanged empty draft and its reply context; older callbacks never overwrite a more recent draft. Quick replies do not erase an existing draft.
- Message actions, quick reply, keyboard scroll callbacks, chat history and gift-wall callbacks check the originating visit. Gift-wall actions cannot launch from a stale room. History and gift-wall reads require the server.
- 26 new executable Java assertions; 265 backend tests pass, as do existing 18 presence, 16 seat, 17 reaction, 13 music and 28 voice assertions, gift policy checks and repository source regression checks. Emulator test file passes Node syntax check only.

Limitations: Android SDK/Gradle and Firebase emulator dependencies unavailable locally; direct GitHub DNS unavailable. No APK, production deployment, physical-device or live RTC acceptance. Do not certify Party Room as complete. No remote writes made.
