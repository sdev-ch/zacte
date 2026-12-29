<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Media intelligence preview — 0.1.4
## Increment 1: bridge discovery and independent decoding
An exact top-frame anonymous public HTML media observation with an accepted MIME family may now enter a separate bounded, document-scoped probe inventory irrespective of URL suffix. Existing public CORS/cache rules, credential/query exclusion, exact frame and URL correlation, navigation reset and freshness still apply. Existing legacy selection is unchanged. A new candidate is not a cast-ready source: the user opens it in NativeMediaPanel, StreamProbe inspects a bounded prefix, and Media3 must confirm playback before its existing explicit cast action becomes enabled. Unknown MIME and known fragments remain observations only. A misleading suffix does not grant independent access.
 
## Increment 2: shared MIME registry and immediate revocation
The versioned media-formats.json is the canonical MIME-family and decoder-routing table. The generator produces GeckoView JavaScript and Java StreamFormat sources; CI fails on stale outputs. Unknown audio/video families remain observation hints, not new decoder claims. Existing StreamFormat.fromMime compatibility is preserved, while StreamProbe uses decoderMime. No new dependency or runtime plugin loading.
When an exposed source fails, redirects, or changes public-policy or format, the observer sends a tab-scoped address-free revocation. Native clears both candidate inventories and direct/reference proofs immediately. This deliberately invalidates all choices for that tab; fresh observation can re-establish eligible candidates. It does not terminate active independent playback or prove receiver support.

## Follow-up gates
- Add owned HTTPS fixtures with extensionless and misleading paths, MIME mismatch, partial content, redirect and decoy responses; validate native playback and no transfer before proof.
- Replace the duplicated format rules with a versioned registry and typed evidence, keeping legacy compatibility until receiver acceptance.
- Add bounded document generations and per-player proof lifecycle, including invalidation and cache/buffer scenarios.
- Separate identification and decoding adapters; investigate single-connection probing, native capabilities and optional formats.
- Validate actual ARM64 hardware, TV/PC receiver playback, CPU/memory and recovery stress before stable claims.

This increment does not claim arbitrary protocol support, DRM bypass, unknown-format decoding, automatic cast, or a new published APK. Keep version 0.1.4.

## Increment 3: user choice and session-aware playback
Explicit HTTPS inputs may carry query parameters and can be probed locally; this does not automatically export a temporary access link. Session-bound playback has a clearly labeled Android casting route in the browser. The native panel distinguishes local playback from the permanent-link receiver protocol; the existing receiver protocol, automatic public candidate policy and private history policy are unchanged. Device casting support and authenticated receiver playback require further integration and tests.

## Increment 4: explicit temporary-link handoff
The encrypted authenticated receiver protocol already accepts URL parameters. BrowserCast now separates permanent automatic source evidence from explicit HTTPS handoff. User-selected signed/temporary links can be sent without stripping parameters after the user chooses the receiver; the receiver reports its own playback result. Native Player no longer hides casting for temporary links. No protocol migration, no automatic cookie export. Real Java-to-desktop TCP fixture verifies exact temporary URL and controlled receipt; physical playback and session-bound cookie-dependent casting remain separate validation work.

## Increment 5: receiver CI resource efficiency and temporary playback evidence
The previous Android run passed the format, observation and Java unit checks but stopped at an occupied HTTP companion port (38742) in the TCP-only integration test. The TCP harnesses now explicitly start only the authenticated TCP transport; normal desktop startup retains both transports and discovery. Receiver decoding cases run sequentially with a single dependency/fixture preparation rather than eight repeated installations, retain per-format evidence and aggregate failures. A ninth fixture checks that the actual Player preserves the exact query of a temporary URL and decodes the media; the fixture server returns 403 if it is missing. No real credentials or provider streams are used. Actual CI results and physical device tests remain separate.

## Increment 6: physical user feedback — rotation, discovery and protection
The Android manifest previously handled uiMode only, so rotation could destroy the Activity and all Gecko sessions. Handle orientation/screen configuration changes in-place and preserve chrome/fullscreen state. Add landscape/portrait smoke assertions for exact session identity and active page, and exercise the independent player from a genuinely detected iframe source, not a hard-coded test URL. A session-bound content script now reports actual playing direct HTML media as a local candidate independently of public cache/CORS/anonymous eligibility; the user explicitly opens Player and decoder confirmation remains required. Dynamic candidate rows update while the panel is open. Blob/MSE/DRM and cookie-bound media without an independently usable direct source still require dedicated supported playback adapters. Gecko runtime uses strict ETP lists with existing user toggle; Obfusgated domain-block test is an external benchmark, not a security certification; score requires a real device retest. No score improvement is claimed before measurement.
