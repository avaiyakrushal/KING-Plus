# KING Plus V10.0.189 — Account switching

Continues V10.0.188. Android version code 468. Existing signing config, Firebase project, Party, games, Home and ME assets retained.

- ME > Settings and ME > Settings > Account & Security now expose **Switch Account** and **Log out**; the legacy Settings uses the same implementation.
- Confirmation is required, and a stale confirmation cannot sign out a different authenticated UID. Sign-out removes the local session name/provider and pending room invite, signs out Firebase and attempts Google sign-out, cancels shown notifications, and relaunches login with a cleared task stack. The existing Gmail sign-in path requests a fresh account selection. No cloud account or profile deletion, revocation, asset removal or blanket preference wipe is performed. Existing profile UID isolation is retained.
- Push registration for the old UID is unlinked on a best-effort basis before local sign-out, with a 1.8-second timeout to permit offline sign-out. Offline delivery and Google account chooser behavior require device tests; a failed unlink may leave old push registration until cleanup.

Validation in this environment:
- Node backend: 265/265 passed.
- All 23 configured Python source check scripts passed, including new account-switch checks.
- 14 workflow Java regression groups passed (including Party voice, music, reactions, seats, presence, chat, mic queue, role and actions).
- Added two Android instrumentation tests for Settings routes, cancellation, actual Firebase sign-out and signing back into the same emulator account without deleting it. Not executed locally (Android SDK/Gradle and emulator unavailable).
- APK not built; no GitHub upload or Firebase deployment performed. No Super Admin rights changed.
