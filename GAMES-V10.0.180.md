# KING Plus V10.0.180 — verified game request recovery

Continues the uploaded V10.0.179 source. Existing project, application ID, assets, signing configuration, Home/Party/ME, login and Firebase rules retained. No new project.

## Changes
- Nine five-round mini games reject future stage requests even when the player's current choice is already locked; valid earlier retries remain read-only and report match completion.
- Memory, Domino, Reaction and Sheep reject future revisions; invalid requests cannot change the board or score. Completed timed actions can still recover prior results. Memory detects incompatible saved private documents rather than treating them as card boards.
- Bingo permits idempotent reconnect join for a player with a valid existing card after start, deduplicates waiting participants, rejects future draw counts, and retains read-only stale draw retries.
- Carrom permits both players to submit a rematch vote from the same finished-board revision; the second vote advances the board once, duplicates do not alter scores, and stale actions are rejected once the new board begins. Repeated joins/votes with no revision change do not write the board.
- Added six Node regression tests (including tests exercising nine distinct series types) and extended the existing real Firestore transaction suite for future-stage rejection, Bingo reconnect, and concurrent Carrom rematch. The real Firestore suite is syntax checked only.

## Verified locally
- Baseline 259/259 and updated 265/265 Node backend tests passed.
- Existing CI Python source checks, Java Ludo/Carrom rule suite (10,257 assertions; 40 full Ludo simulations), Domino/navigation suite (154,227 assertions; 200 full Domino simulations), 20 Party routes, 13 aliases, result feedback, series result formatter, Carrom replay decoder, Party voice and gift policy suites passed.
- No production Firebase deployment, Android APK compilation, or actual two-device tests. Firebase npm offline installation failed because dependencies were missing; Git transport could not resolve github.com; Android SDK/Gradle unavailable. GitHub PR #181 and build #264 are still older than this archive; no branch changes made by this session.
- New revision checks are stricter by design. No claim of 100% completion. Reconcile the complete archive with the existing branch and run all CI tests on its exact SHA before deployment; preserve the existing minimum-client migration boundary and test each game end-to-end on real phones.
