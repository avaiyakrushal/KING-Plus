# KING Plus V10.0.163 — Games verification preview
Based on V10.0.162. No change to existing Party assets, ME or wallet. Free games only.
- Unified 20 Party routes, aliases, verified membership and active-round guards. The Games page now offers a choice of all 20 Party games instead of forcing RPS. Dedicated Ludo/Carrom/Bingo boards remain separate from lightweight synchronized rounds.
- Online Carrom waits for the server-confirmed revision after a successful callable response before allowing another action. Local Carrom gets shot-start sound; Party round result gets a one-time neutral click and scale effect on an observed active-to-closed transition, not on history/cancellation.
- CI includes seven additional existing Firestore emulator test suites (RPS/dice, TTT, draw, social roles, sheep, forged score, rematch) and a new Java routes/feedback test.
- Executed locally: 20 routes, 13 aliases, unknown route, 8 result-feedback assertions; 6 Carrom JS tests; 10,257 Ludo/Carrom rule assertions incl 40 Ludo simulations; server/client dice vectors; 154,227 Java assertions incl 200 Domino simulations; original route test; source regression checks (see appendix).
- Not run: Android build, emulator tests, Firebase deployment, physical phone sound/animation, two actual phone multiplayer. New Carrom revision wait and Android UI code not runtime tested. Full tournament-standard rules, full multiplayer versions of all mini-games and production fairness remain incomplete. No claim of 100% completion. See GAMES-V10.0.162.md for acceptance checklist.

## Local source check log
PASS tools/android16-media-uri-v10070/check_source.py
PASS tools/four-pages-v10048/check_source.py
PASS tools/party-gifts-me-v10064/check_source.py
PASS tools/home-me-party-v10067/check_source.py
PASS tools/discover-follow-name-v10074/check_source.py
PASS tools/social-follow-name-v10075/check_source.py
PASS tools/discover-hot-pages-v10076/check_source.py
PASS tools/party-rejoin-choice-v10077/check_source.py
PASS tools/me-profile-gift-history-v10093/check_source.py
PASS tools/me-profile-parity-v10078/check_source.py
PASS tools/me-profile-parity-v10079/check_source.py
PASS tools/me-profile-parity-v10080/check_source.py
PASS tools/me-profile-parity-v10081/check_source.py
PASS tools/me-profile-parity-v10082/check_source.py
PASS tools/me-profile-parity-v10083/check_source.py
PASS tools/me-profile-parity-v10084/check_source.py
PASS tools/me-profile-parity-v10085/check_source.py
PASS tools/me-profile-parity-v10086/check_source.py
PASS tools/me-profile-parity-v10087/check_source.py
PASS tools/me-profile-parity-v10088/check_source.py
PASS tools/me-profile-parity-v10089/check_source.py
PASS tools/production_smoke_check.py
