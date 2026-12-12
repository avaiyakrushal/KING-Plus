# KING Plus V10.0.184 — Party presence and voice recovery

Based on the exact supplied V10.0.183 source. Existing games, home, profile, Firebase rules, artwork, music and reaction policies are not replaced.

- Coalesce simultaneous heartbeat requests within a room visit. A delayed completion from the previous visit cannot release the new visit's in-flight guard. A heartbeat now checks the room's existence and closed flag inside the membership transaction before updating presence.
- Voice recovery and reconnect gift recovery verify the exact server UID and session ID. Delayed voice recovery callbacks cannot clear a new recovery request; reconnect cooldown uses elapsed time and resets for a new visit. Successful heartbeats retry pending voice recovery subject to the existing consent, foreground and network checks. Old Jitsi instance callbacks cannot change the active voice instance state.
- Missing-member recheck distinguishes a replacement session from a valid current session. Only one rejoin dialog opens, and listener teardown dismisses it and cancels its queued recheck. This does not provide server-side RTC authentication or guarantee delivery after process death.
- Added 18 executable Java assertions for session matching and the per-visit single-flight guard, wired into CI. Existing 16 seat, 17 reaction, 13 music and 28 voice assertions pass, as do 265 backend tests and the CI source regression checks plus the presence check.

Limitations: Android SDK/Gradle and Firebase emulator dependencies are not installed here. No APK built, no two-phone tests, no Firebase deployment, no GitHub upload (direct DNS access to GitHub unavailable, remote version older). Jitsi/Cloudflare transport and production access are not verified. Party is not certified complete.
