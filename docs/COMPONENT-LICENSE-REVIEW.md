# Component license review — preliminary inventory, not clearance
Date: 2027-01-02. Source baseline: 2312255d847ef4d5714b5b982d3bf1aa92461acc.
AIO original code newly licensed under AGPL-3.0-only. Earlier Apache and GPL grants remain valid; no blanket change of file SPDX identifiers or third-party notices. This review does not certify the packages or authorize publication.

| Declared dependency | Version in baseline | Initial classification / next check |
| --- | --- | --- |
| AndroidX Media3 (Player, Browser) | 1.6.1 | Apache-2.0 upstream; preserve license, NOTICE and review resolved AARs/transitive dependencies. |
| AndroidX WebKit, AppCompat, Activity, Core | 1.12.1, 1.6.1, 1.9.3, 1.13.1 | Apache-family upstream; inspect exact resolved artifacts and notices. |
| ZXing core / JourneyApps embedded | 3.3.3 / 3.5.3 / 4.3.0 | Apache-2.0 upstream; verify exact artifacts and notices. |
| Kotlin stdlib / OkHttp DoH | 1.8.22 / 4.12.0 | Apache-2.0 upstream; verify transitives. |
| Google Cast framework (Remote and legacy Browser) | 21.4.0 | HOLD: SDK/API terms and closed-source binaries; determine combined-work/system-library status, redistribution permission and corresponding-source obligations. Consider removing or isolating optional Cast integration if incompatible; no exception authorized yet. |
| Mozilla GeckoView (Browser Mobile/TV) | 162.0.20261218144139 | MPL-2.0 and multiple third-party licenses; review exact source revision and binary notices, MPL §3.3 and Exhibit B; no blanket relicensing. |
| HLS.js / mpegts.js / dash.js | 1.6.13 / 1.8.2 / 5.3.0 | Apache-2.0 / Apache-2.0 / BSD family respectively; copied vendor license texts exist, verify package content, attribution, sources and modifications. |
| Electron / Chromium | 45.8.2 | Electron MIT, Chromium mixed licenses; inspect bundled license files, exact corresponding sources for applicable components and codecs. |
| bonjour-service | 1.4.4 | Resolve package license and all transitives; pending. |
| electron-builder | 26.18.0 | Build tool; inspect installer runtime/NSIS notices and distribution scope. |
| qrcode.cjs | in-tree | Preserve desktop/QRCODE-LICENSE; confirm provenance and license of exact file. |
| Media, fonts, images, test fixtures | per artifact | Separate asset rights; verify credits and actual packaged files. |

## Rules
Apache-2.0 section 4 permits different terms for additions or a derivative whole while keeping original license, notices and modification attribution. GPLv3 and AGPLv3 section 13 allow a combination under their respective grants; GPLv2-only cannot simply be combined with AGPLv3. MPL-2.0 secondary license route is conditional. MIT/BSD-family licenses normally allow incorporation with notices, not removal of upstream rights. No proprietary SDK is declared open source solely because the consuming app is open source.

Remaining before any new native release: resolve complete dependency graphs per variant, capture exact hashes/licenses/NOTICE/source URLs, assess proprietary or incompatible code, identify ownership and historical file grants, verify corresponding source/build instructions and package notices against actual APK/EXE, independently review. Keep existing distribution gate closed until genuine review.

Primary sources:
- https://www.apache.org/licenses/LICENSE-2.0
- https://www.apache.org/licenses/GPL-compatibility.html
- https://www.gnu.org/licenses/agpl-3.0.html
- https://www.gnu.org/licenses/license-list.html
- https://www.mozilla.org/en-US/MPL/2.0/
- https://www.mozilla.org/en-US/MPL/2.0/FAQ/
- https://developers.google.com/cast/docs/terms/
- https://developers.google.com/terms/
- https://developers.google.com/android/guides/opensource
- https://github.com/androidx/media/blob/release/LICENSE
- https://github.com/video-dev/hls.js/blob/master/LICENSE

## Evidence collection (not approval)
The declared dependency inventory is now supplemented by a separate read-only CI workflow. Android runtime variants produce resolved modules, artifact SHA-256 and raw Maven POMs including unresolved POM entries; the npm jobs retain platform-resolved lockfiles, package metadata, notice bytes and Electron/Chromium binary notices. Includes the filter-lab dependency tree (Ghostery adblocker 2.20.3 and esbuild 0.25.12); the pinned filter-list snapshot and its GPL notices require separate source/asset review. These resolution runs are not yet same-run packaged-file inventories and cannot certify a particular installer, inherited POM license, native library or codec. No approval file generated. Google Cast terms §7.1 distinguish open-source components from other SDK software; Android Play services docs describe embedded client libraries, so an AGPL system-library exception is not assumed. Preserve Cast functionality pending review; no new distribution of affected binaries until the combination and redistribution rights are resolved.
References: https://developers.google.com/cast/docs/terms/ ; https://developers.google.com/android/guides/overview ; https://www.mozilla.org/en-US/MPL/2.0/FAQ/ .

### Evidence pipeline repair
Initial CI 53270793272 failed before collection: obsolete Android SDK tools installation and a Windows path-validation error. Use the hosted SDK, platform-aware relative paths and canonical filesystem checks; add synthetic traversal regression test. Capture bounded notice entries from resolved AAR/JAR archives as well as raw POMs. No product source, functionality, SDK permission or release gate changed. The evidence is not approval.

## Decision — 2027-01-02: local protocol only
Owner authorizes removing Google Cast SDK integration in favor of Zacte Connect. Remote and legacy Browser no longer compile or link the SDK; their SDK menu/activity/resources and SDK-only test are removed from the active branch (historical revision 8f63989ef4f066b09c7de1a8607bcf9705723ef8 retains implementation). Zacte LAN discovery, QR pairing, authenticated commands, media handoff and compatible Zacte TV/Windows receivers retained. Standalone Chromecast receivers without Zacte are not supported by this replacement. The separate optional external system remote app launcher is not a linked SDK. Technical CI and release eligibility now separate; missing approval skips public binary distribution, never invents a clearance. Remaining dependency and corresponding-source review still required. npm parent lock metadata is recorded unresolved without accessing outside project. No product capabilities claimed validated until CI completes.

### Evidence scope correction — 2027-01-02
CI 53272150553 collected 24 Web, 294 Desktop and 41 filter-lab npm records, but failed on an assumed Electron npm installation directory. Android and Browser evidence jobs passed. The npm job now explicitly records that actual runtime notices require separate same-build evidence. Windows packaging collects Electron/Chromium notices from win-unpacked, records their hashes and completeness, and uploads a distinct artifact; missing notices remain an explicit unresolved distribution issue, not a fabricated legal approval. No compilation capability or release review requirement is removed. The independent protocol decision is normative in CORE-PRODUCT-FIRST.md.

### Windows package isolation
The completed 53273333699 npm artifact shows an unexpected `zacte: file:..` parent dependency in the generated Desktop lockfile. Windows build 53273333724 logs show a nested copy of the runtime inside that dependency, despite successful compilation. Actual Electron/Chromium notices are complete (artifact 18455223649). New isolated build stages only the app file allowlist, installs npm dependencies outside the repository, rejects parent links, checks packaged runtime, and retains exact build manifest and lock. No runtime feature or installer format removed; CI pending. Review all remaining dependencies normally.

### Windows isolated packaging follow-up
CI 53276993483 caught an npm-generated `zacte: file:..` in the mutable Desktop manifest before workspace creation. Unit-test installation now uses `--no-save --ignore-scripts --package-lock=false`, with a tracked-manifest check; isolated staging also removes only that exact known self-reference and rejects other local dependencies. Regression fixture covers the exact mutation and an unrelated forbidden local dependency. Full EXE build still requires validation. No new public distribution approval.
