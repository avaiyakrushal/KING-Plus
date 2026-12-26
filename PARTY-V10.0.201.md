# V10.0.201 — Party reaction delivery recovery

- Send the reaction event and chat message atomically using a transaction that verifies the current member session and room is open. Offline transactions fail rather than queue an old-visit reaction.
- Retry confirmed effects when the visual layer has not been laid out, for at most 12 attempts at 125 ms, capped at 40 pending events; discard retries on visual cleanup, room/listener change or loss of foreground.
- Keep existing reaction catalog, animation, gift prices, mic consent and billing unchanged. No new paid service.
- Source guards added. Build and physical two-device verification are required; this is not final Party Room acceptance.
