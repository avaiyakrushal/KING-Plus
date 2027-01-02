# V10.0.206 — Live Party catalog synchronization

V205 Android build and Android 16 instrumentation succeeded, including generation of 198 new GIFs. Inspection identified a separate integration defect: Firestore's existing token allowlist rejected IDs 256–453, so successful local preview tests did not establish live delivery. This change extends the exact canonical free-token range to 453 while retaining historical permissions, VIP/level checks and rejecting malformed/out-of-range tokens.

The emulator test now exercises all 200 currently selectable GIFs through the session-bound room transaction and reads both event and message on a second authenticated client. It tests malformed, out-of-range and stale-session attempts. A source parity check protects the allowlist.

Production prerequisite: the updated Firestore rules must be deployed to the actual KING Plus Firebase project by an authorized deployment process. No production deployment or physical two-device RTC test is claimed here. No paid service or wallet pricing change.
