# Zapnoria Browser — Chromium migration

Decision 2026-12-28: develop a full Chromium browser rather than replacing one WebView wrapper with another. Branch inherits PR #6; keep the existing Android app and published release untouched until parity.

## Upstream
Chrome Android 159.0.8154.112 was announced on 2026-12-17 (https://chromereleases.googleblog.com/2026/12/). Candidate baseline tag, not yet fetched or verified against an immutable commit. Before compiling, resolve the tag in the official Chromium repository, check current security releases, record the full commit SHA and depot_tools revision, then sync dependencies with gclient. Build script deliberately requires a clean checkout at that exact SHA and refuses undersized machines. Linux x86_64, 100 GB free minimum, 8 GB RAM minimum, >16 GB recommended (https://chromium.googlesource.com/chromium/src/+/main/docs/android_build_instructions.md). Prefer a dedicated 200 GB+ Linux worker. No new paid service authorized.

## Architecture
Use chrome_public_apk for full browser baseline, not ContentShell or SystemWebView. Port navigation protection as browser-process policy with user override and native history/omnibox always available. Audit network response metadata via trusted internal instrumentation, then correlate playback events. CDP laboratory only; no remote debugging interface in distributed builds. Aggregate MIME/status/range/redirect/byte counts; no raw cookies, tokens, bodies, URL export or protected media reconstruction. Retain origin isolation, TLS validation and sandbox. No changes to DRM or entitlements. Independent media playback and supported receiver handoff only.

## Gates
1. Baseline APK builds and installs separately on arm64 phone and x64 emulator.
2. Controlled Chromium laboratory reproduces actual decoding, response MIME, redirects, range and failures for extensionless independent fixture; cross-origin/OOPIF and service worker cases follow.
3. Native audit integration and popup/navigation controls, performance/privacy tests.
4. Port Zapnoria library, AIO logo, address suggestions, tabs, FR/EN, Media3 and authorized Cast; do not copy private browser profiles or sessions. Verify security and licensing, package identity/signing/update strategy and minimum Android version (upstream current docs say Android 10).
5. Compare PR #6 and Chromium using same fixtures and physical phone, with no feature regression. No release until gates pass.

Local full build unavailable: 30 GiB free, 5.8 GiB RAM. Local desktop Chromium navigation to the test fixture was refused by environment policy (ERR_BLOCKED_BY_ADMINISTRATOR), so no local playback pass. CI lab is separate. No full Chromium APK or production migration yet.

## Lightweight path (approved continuation)
Use the installed Chromium-based Android WebView provider as the embedded engine rather than ship an unmaintained or test-only ContentShell APK. BrowserCompatibility adds explicit AndroidX Custom Tabs handoff of a stable public page to a supported installed browser (Chrome/Chromium where available, otherwise the user's compatible browser), with a browser chooser fallback. The other browser uses its own existing login/session; no WebView credentials are transferred, no external tab traffic is inspected, and Zapnoria Shield/DNS does not apply there. The confirmation explains this. Actual installed WebView package/version is shown in diagnostics and About. A test covers stable page-only handoff and engine identification. Full Chromium source build remains a distinct future track, not claimed as implemented. No new fees, Google registration or version changes.

Laboratory evidence: run 52275587164 failed installing Playwright 1.51 on Ubuntu 26.04. Pinning Ubuntu 24.04 enabled installation; run 52276349414 then failed its MP4 decode assertion. Cause not yet proven. The next revision uses a controlled VP8 WebM fixture and reports MP4 canPlayType as a capability hint only, not a decode pass; reports actual playback errors. The browser lab is not the Android app. References: https://developer.android.com/reference/androidx/webkit/WebViewCompat ; https://developer.android.com/develop/ui/views/layout/webapps/custom-tabs ; https://chromium.googlesource.com/chromium/src/+/main/android_webview/docs/webview-shell.md .
