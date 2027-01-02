# V10.0.205 — consolidated Party Room update

- Replace the visible 80-GIF catalog with 200 selectable GIFs: original IDs 200/201 retained; 198 new IDs 256–453 generated as 11 original shaded character families with 18 different actions. They are generated 2D GIF artwork with 3D-style shading, not 198 individually modeled 3D objects. Existing chat IDs remain parseable; older catalog entries are retired from the picker. Both phones need the latest app for new reactions.
- The existing catalog contains 150 sendable gifts plus 12 preview-only VIP items. Known catalog gifts use full-stage effects, including inexpensive gifts; paid gift prices and wallet rules are unchanged. Existing filter gifts retain their separate seat-avatar effect.
- Free gift chat/event writes verify sender and recipient sessions in a single online transaction, preventing stale queued gifts. No new paid service.
- Chat name/header and badge rows can grow instead of using a fixed height. Includes previous voice recovery and live atmosphere changes; actual two-device audio, gift receipt, Firebase production configuration and exact visual acceptance remain unverified.
- Android instrumentation checks all 200 GIFs decode and animate, unique preview frames, and the 150 gift catalog. CI must pass before release.
