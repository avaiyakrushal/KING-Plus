# KING Plus V10.0.164 — Carrom authoritative replay preview
Continues the V10.0.163 source archive; no new project. Server computes a compact sampled trajectory of actual disc motion, stores it in lastShot.frames as flat strings (bounded to 92 frames), and returns the same authoritative revision to participants. Android interpolates the sampled trajectory, blocks controls during playback, falls back to old-server settled-position animation, validates forward aim and unobstructed striker position, and avoids stale delayed win audio on a different revision or after stopping the activity. SoundPool now keeps a short-lived pending play while a sound is loading. Existing free freestyle Carrom rules preserved; no real-money play or paid stakes added. This is compressed replay of server physics, not real-time simulation on both devices.

## Verified locally
- 9 Node Carrom tests pass (6 previous and 3 new tests), including up to 50 sequential server shots, same simulated client snapshots, no fake trajectory, stale revision, and reconnect.
- Java replay decoder/interpolation/bounds test passes on real Node-generated frame data.
- Ludo/Carrom 10,257 rule assertions, 40 simulated Ludo matches, server/client dice vector test; 154,227 Java assertions including 200 Domino matches; 20 route identifiers, 13 aliases and 8 feedback assertions; 22 prior source checks.
- Four WAV files decoded as non-silent PCM, not a device playback test.
- Changed Android classes parsed by JDK compiler, syntax-only, not Android compilation. CI adds decoder cross-runtime test.

## Still NOT complete
Full versions of all 20 multiplayer games: the 17 ordinary/role Party rounds retain simplified existing implementations, not all full local-game adaptations. Tournament-standard Carrom rules not implemented. Trusted randomness and authoritative results not complete for all client-scored party mini-games. Android SDK/Gradle and actual phones/Firebase emulator unavailable here. No Android build, signed APK, GitHub push, Firebase deployment or two-device live results. No claim of full completion.

## Two-device acceptance (not executed)
Use a staging Firebase project and two separately authenticated devices. Test all 20 routes and each game's start, invalid moves, finish, rematch, back to party, disconnect/reconnect and sound/animation. For Carrom verify identical revision and trajectory (first shot, pocket, foul, queen, finished match), no duplicate shot, rematch and changed member access. Check sound on first interaction and mute/volume behavior. Validate real Firebase security rules before production deployment. See GAMES-V10.0.162.md for full acceptance checklist.
