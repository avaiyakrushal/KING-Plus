# KING Plus GIF asset update — local source preview
Base: verified Build #264, v10.0.154-party-tools. This is not an Android build or a GitHub commit.

- 24 currently approved emoji IDs: 0–11 and 176–187.
- 32 highest priced paid gift IDs: 32–63, from the 64 paid entries. The remaining 98 non-diamond items are unchanged.
- Every asset is a multi-frame looping GIF. Emoji 192×192; gift 320×320. Individual frames are palette-limited with binary transparency. The included manifest has the original IDs and prices. Newly generated animal illustrations, three generated face animations and legacy face artwork with new motion are used. Gift images use existing KING Plus art with new motion, not new bespoke 3D models.
- Local playback has a bounded software raster buffer; failed decode or render falls back to prior native artwork. Gift delivery, pricing, permissions, wallet and Firebase event logic are unchanged. Gift playback uses the existing room overlay; the native gift preview/receipt completion lifecycle remains in place.
- No version/signing, account, or backend configuration changes.
- Android build and physical two-device test still required. Validate actual transparency, timing, asset look, Android 8–16 rendering, and low-RAM performance before release.
