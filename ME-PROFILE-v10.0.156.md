# KING Plus 10.0.156 Me profile preview

Based on the cumulative 10.0.155 Royal Party source ZIP. Party source and assets unchanged by this revision.

Changes:
- Profile upload can prepare camera photos up to 25 MiB via a private temporary file and sampled decoding, leaving the shared room-cover preparation path unchanged. Temporary file cleanup is attempted in finally.
- Android system picker, document provider, then GET_CONTENT fallback. No broad storage permission added.
- Me and Edit Profile show upload progress. Cache the newly saved avatar only after the Firestore batch succeeds; memory cache bounded at 4 MiB and keyed by account and URL. A failed upload retains the prior server photo.
- Direct access to Daily Check-in, Medal Wall, Dress & Effects, Rankings, Friends, Following, Visitors and Moments. These reuse existing destinations rather than creating fake data or new account permissions.
- Version code 435. All 56 GIF and 12 poster assets retained.

Validation: Java syntax parsing for changed Java files; all 22 source regression scripts selected by kingplus-android-verification.yml passed. No Android SDK/Gradle build, device/emulator runtime or real Firebase photo upload verified in this environment. The local ZIP is not a GitHub commit or signed APK. Me page parity is not certified complete.
