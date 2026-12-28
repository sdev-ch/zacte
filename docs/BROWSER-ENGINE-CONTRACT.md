# Browser engine independence — development contract

Reference: PR #6 commit 7db7d2e6df17ff532f88a671cfb10696251c78f2, run 52274631377: 13 successful build/runtime jobs. This is not physical device acceptance. PR #7 Chromium experiment remains separate; no full Chromium APK is available.

## Decision
Continue Browser development without committing to one renderer. WebView is the tested reference. Evaluate GeckoView as a separate Android prototype using Mozilla's built-in WebExtension interface. Full Chromium is an optional future track. Custom Tabs are an explicit external compatibility route, not an auditable embedded engine.

## Shared decision contract
MediaDecision is plain Java: PAGE_ONLY, REQUEST_HINT, DECLARED, ACTIVE_FRAME, SELECTED_PLAYER evidence; states distinguish observed, classified, active, selected, restricted, rejected and expired. Selected source is not independent decoder verification. First-frame and receiver confirmation remain separate. No renderer may mark a stream castable simply from its URL, and no protected-session reconstruction or credential forwarding is part of this contract. A detected pending Cast re-enters the scan after pairing. User-entered independent direct links preserve their existing explicit path.

## Benchmark protocol (proposed acceptance, not measured)
Use the same locally controlled, authorized fixtures and identical Android emulator/device configuration:
- Direct MP4, WebM, HLS, DASH, finite MPEG-TS, continuous MPEG-TS over controlled HTTPS, audio.
- Extensionless media, cross-origin player, resource failures, multiple media elements, media surviving more than 30s, switch tabs and resume, navigation protection and legitimate OAuth redirects.
- Protected or browser-only players: correct negative outcome, supported handoff only.
- Measure actual decode/progress, candidate false positives, p95 detection delay, memory, package size, time to launch, CPU, network behavior, accidental popup blocking and navigation breakage. Report counts and failures; unknown stays unknown.
- Require both engines to preserve browser sandbox, TLS checks, origin isolation, private session boundaries, accessibility and existing product functions.

GeckoView prototype must use a currently supported pinned Maven artifact from Mozilla, isolated application/build variant, and a built-in extension scoped to the controlled benchmark origin first. Aggregate network metadata and playback events only; no raw headers, cookies, bodies, protected resources or external tab monitoring. Do not install both engines in a production APK before comparison. Desktop Firefox results do not prove Android GeckoView results.

Sources: https://source.firefox.dev/docs/mobile/android/geckoview/index.html ; https://source.firefox.dev/docs/mobile/android/geckoview/consumer/web-extensions.html ; https://source.firefox.dev/docs/mobile/android/geckoview/contributor/geckoview-architecture.html .

## Known open issues
Persistent evidence for long-lived playback, engine adapter extraction, true Android GeckoView benchmark, physical phone/TV/PC/Chromecast acceptance, continuous network MPEG-TS. Existing WebView branch stays untouched. No version change or fees. No claim of a verified GeckoView APK.
