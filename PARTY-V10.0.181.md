# KING Plus V10.0.181 — Party music and chat recovery

Continues V10.0.180 without replacing the app. Same application ID, existing signing configuration, Firebase rules, assets and game implementations.

## Changes
- Shared remote audio uses asynchronous MediaPlayer preparation rather than synchronous URL playback on the UI thread. Pending play/pause and position updates are retained while preparing; playback position is bounded to the known duration.
- Ignore obsolete player callbacks; release the old player directly even during preparation, including when finishing the activity. Restore the controller's own shared track on reentry. A deleted server music state clears shared playback. Only the current publishing controller auto-advances on completion.
- Loading, playing and paused status safely handle MediaPlayer state; volume control tolerates preparation. Failed playlist metadata writes attempt to remove the uploaded file.
- Validate the full outgoing reply (including quoted text) against the 500-character limit; late keyboard callbacks are scoped to the active composer and room visit, and do not reopen the keyboard after a successful send when focus was lost.
- Added a standalone Java playback-intent test and wired it into the existing GitHub Actions verification workflow.

## Verified locally
- 265/265 Node backend tests, 13 new Java playback-intent assertions, 28 Party voice assertions, existing voice/gift and gift-filter tests passed.
- Existing Party gifts, Home/Me/Party and production smoke source checks passed.
- No Android compilation, Firebase emulator, deployment or physical two-device test; this environment has no Android SDK/Gradle and no installed Firebase emulator dependencies. Source checks are not a device test. GitHub was not updated: its prior verified branch is older than the supplied source; a complete reconciliation is required rather than pushing partial changes over it.
- Remaining acceptance: two-phone voice, actual IME layout across Android versions, mic seat/lock/mute/kick, background/foreground and rapid room switching, song uploads with device/provider files, audio sync, all GIF reactions and paid gift receipts, Firebase rules/emulator and signed Android build. No claim of 100% Party completion.
