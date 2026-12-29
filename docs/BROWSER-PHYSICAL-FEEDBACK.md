# Physical Browser feedback — 0.1.4

The first public ARM64 preview revealed overlapping Android system controls, an intrusive diagnostic strip, a visible video with no confirmed media source, unclear blocking feedback and excessive download size. It is not accepted as a consumer release.

## Changes under validation
- Apply actual Android window insets, including display cutouts, keyboard and navigation bars. Test on API 35 and 36. Keep touch targets at least 48 dp. Compact address field and optional detailed diagnostics.
- Media panel shows distinct local playback, exact source correlation, denied navigations, denied popups and network errors. A blocked navigation is not an advertisement count. No claim of universal ad filtering.
- Local playback proof independent of transferable source eligibility. For noneligible resource addresses, only a boolean playback signal leaves the content script. Never export private or protected URLs, cookies or tokens. No site-specific extraction.
- Direct handoff remains unavailable. Android system screen casting is explicitly separate from direct media handoff.
- Preserve GeckoView; inspect native engine packaging and report size independently of the UI. 217,687,137-byte ARM64 preview is the baseline. No claimed reduction until measured.

## Acceptance gates
1. Android 15/16 real control bounds; portrait, landscape, three-button/gesture navigation, keyboard and cutouts; physical confirmation required.
2. Controlled HTML5 playback, exact source identity, redirects and privacy regression checks; unconfirmed source must remain unconfirmed.
3. Transparent protection feedback, no false ad counts.
4. Direct media transfer only after authorized receiver integration and acknowledgment tests, on controlled or authorized sources.
5. Public APK, actual size, checksums, build provenance, runtime tests. Previous public preview unchanged until verified replacement.
