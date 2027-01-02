# V10.0.209 — Party music session safety

- Music play/pause/stop writes use an online transaction verifying room open and sender's active membership session. Late callbacks cannot announce failure in a different room.
- Shared playback accepts server-confirmed snapshots only, including metadata changes, and checks room/account/visit/listener identity. A retired player cannot advance the playlist.
- Upload requires online membership and music permissions; failure cleans up the attempted Storage object.
- Production emoji rules deployment run 48740789752 stopped safely because the live rules do not contain the repository's partyEmojiAllowed function. Do not overwrite the production rules blindly. Review actual active rule structure and preserve existing access controls before any deployment.
- Source regression checks added; APK and two-device RTC/music test remain pending.
