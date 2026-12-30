# Zacte 0.1.5 — strict acceptance specification and audit baseline

This is the acceptance specification, not a final certification. The 0.1.5 preview is intended for real demonstrations and funding conversations. The reviewer must actively seek failures, not count features. Do not approve publication from a successful compilation alone.

## Scope and evidence
- Every installed product: Browser mobile/TV/Windows; Player Android/TV/Windows/web; Remote; shared Connect. No public third-party browser extension in 0.1.5.
- Every gate in [acceptance-015.json](../quality/acceptance-015.json) is initially open. Record exact commit, build SHA-256, OS/device, date, action, expected/actual result, screenshots/logs, severity, reviewer. No secret or private URLs in evidence.
- P0 blocks release. P1 needs correction or explicit documented owner exception. A crash, failed security assertion, unavailable target or misleading download never gets waived as a visual issue.
- Use actual physical phone, TV and PC, different local IPs and restart cycles. Emulator/browser fixture evidence is valuable but not hardware validation.

## Gate inventory
- **UX-01 (P0)** — Each product recognizable at 24/48/128 px, adaptive mask, launcher, TV banner, installer and website; AIO original signature. Evidence: Visual capture of each installed product in light/dark, 100/150/200% display scaling.
- **UX-02 (P0)** — Phone touch, TV D-pad focus and back, PC keyboard/mouse; no hidden controls, clipped text or focus traps. Evidence: Device recording of play, stop, cast, settings and recovery, French/English; RTL check.
- **UX-03 (P0)** — Playback intentionally started, pause/stop/exit reachable; no product-added ads, autoplay-next or imposed infinite feed. Evidence: Functional UI test and manual review of Player/Browser/Remote.
- **UX-04 (P0)** — Branded Zacte errors: offline, DNS, TLS, playback, invalid QR, rejected connection; no bypass. Evidence: Induced failures with screenshots, successful retry and certificate rejection.
- **UX-05 (P0)** — Radio station name, provided artwork or initials, type, play/pause/volume; no anonymous black view. Evidence: Real audio decode plus visible artwork/name on Android, TV, Windows, web; switch back to video.
- **MEDIA-01 (P0)** — IPTV, VOD, films, series, documentaries, live, audio and user media; exact URL/query and supported format preserved. Evidence: Fixtures and lawful real sources; HLS/DASH/TS/MP4/audio, extensionless and temporary URLs.
- **MEDIA-02 (P0)** — Independent decoding and receiver proof; distinguish detected candidate, requested, loading, rendered, audio playing, failed. Evidence: Phone→TV and phone→PC with video and audio; receiver frame/position evidence, wrong/expired link failure.
- **CONNECT-01 (P0)** — One-time authenticated QR, persisted encrypted association, multiple receivers, rename and forget. Evidence: Actual phone/TV/PC restart, no repeated scan; verify encryption and revoked credentials.
- **CONNECT-02 (P0)** — LAN discovery, address change and offline receiver; no unauthenticated media delivery or duplicate send. Evidence: DHCP change, wrong key, replay, duplicate request, isolated Wi-Fi, dual stack where supported.
- **CONNECT-03 (P0)** — Communication protocol and threat model: bounded messages, authenticated encryption, nonce uniqueness, replay protection, authorization, cancellation and timeouts. Evidence: Code review, negative fixtures and local packet capture without secrets in logs.
- **SEC-01 (P0)** — No secret or signed URL leakage in logs/history; no TLS interception, no silent DNS override; local privacy by default. Evidence: Inspect packet/log evidence, permissions, storage, dependency and license inventory.
- **ADS-01 (P1)** — User-selectable reversible filtering, useful media and pages preserved, public filter snapshots verified and updated locally. Evidence: A/B with same URLs/device; block counts plus visible nuisance, network, CPU and memory; no guaranteed universal removal.
- **PERF-01 (P1)** — Measure cold/warm start, peak and retained RAM, CPU, battery/network, playback stability and cast latency. Evidence: Repeat same controlled scenarios, record median/p95 and device specs; investigate regressions before release.
- **BUILD-01 (P0)** — All planned APK/EXE built from same immutable revision; version 0.1.5, hashes, signatures, SBOM/notices, reproducible inputs. Evidence: Clean installation and update tests; no links to absent assets.
- **BUILD-02 (P0)** — Standalone Browser Windows uses Gecko; TV Browser works without touch; no public Chromium extension distribution. Evidence: Actual Windows Gecko build and smoke, actual Android TV Browser D-pad/IME/fullscreen test.
- **SITE-01 (P0)** — Responsive landing, correct identity, verified downloads and truthful platform status; no obsolete branding/extension. Evidence: Real browser captures at 390/768/1440 px; link integrity and release provenance.
- **FUND-01 (P1)** — Funding demo and cost model: no unverified promises, no attention-based revenue; distinguish hardware and emulator results. Evidence: Physical demonstration, budget and validated demand evidence; funding remains uncertain.

## Audit baseline (observed before latest icon changes)
| Area | Evidence | Result |
| --- | --- | --- |
| Gecko Android Browser, Android 15/16 | [52605028738](https://github.com/sdev-ch/zacte/actions/runs/52605028738), d6d549b6 | Build + both emulator smoke jobs passed |
| Windows Player, Remote | [52605028979](https://github.com/sdev-ch/zacte/actions/runs/52605028979), d6d549b6 | Build jobs passed; full suite failed |
| Landing | same run | Obsolete expectations for retired APK/extension links; tests updated at 252c1419; new outcome must be checked |
| Android TV receiver | [52604391609](https://github.com/sdev-ch/zacte/actions/runs/52604391609), 3b723f70 | Prior build and emulator test passed |
| Radio presentation change | [52604598233](https://github.com/sdev-ch/zacte/actions/runs/52604598233), 1f23eef2 | Build passed, emulator instrumentation process crashed; root cause undetermined; blocks release |
| Standalone Windows Browser | none | Gecko port not implemented |
| Physical multi-device acceptance | none | Pending |

## Funding readiness
The demo should show: choose a media source → open a clean player → pair once → send to TV or PC → stop and leave. Explain local-first engineering and the optional filters. Present the cost of hardware, engineering time, tests, maintenance and distribution separately. Do not claim guaranteed funding, demand, universal ad removal or complete platform support. Test the offer with real users before committing to a revenue model.

### Icon revision — owner review required
The selected linked Z is the suite mark and is reused inside Browser and on Player. Remote and Connect have standalone functional symbols, without a forced Z. Reject decorative effects and generic unbranded Browser marks. Review design family together at 24, 48 and 128 px, compare actual adaptive mask, Windows installer/taskbar and TV launcher. Generated files are not proof of visual acceptance. See [design study](../branding/DESIGN.md).

### Color acceptance — Mineral Jade 2027
Reference pairs pass a calculated 4.5:1 contrast minimum. This is not a full accessibility audit. Verify actual text, focus, controls, disabled states, radio artwork and playback overlays in light/dark and optional themes, including TV viewing distance and SDR/HDR. Master Z and AIO geometry unchanged.

## 2027 approved palette and test distribution
Owner approved Mineral Jade on 29 Dec 2026. Geometry unchanged. All test packages remain development artifacts until release gates pass. Android Player is built once and checked on both phone and TV emulators. Collect instrumentation output and logcat in one shell even if instrumentation fails. Do not treat an emulator or build failure as a pass. Windows EXE hashes and signature status must accompany each candidate. Public 0.1.4 fallback links use the public version, not the development version; retired extension removed from generated download page. Browser Windows remains a separate Gecko implementation gate.

### Player return and mobile gestures
Regression report: closing the independent Player may reveal an interrupted source tab. The original Gecko session is now prioritized during Media3 playback, with page media suspended, a best-effort explicit pause, and a RAM-only saved state tied to the loaded page. On Player close, healthy sessions are retained; interrupted sessions get one automatic restoration attempt, falling back to the saved URL if no matching state exists. Session state is not a guarantee of live DOM/media position after a content process death. Branded recovery includes approved Z, recovery icon, explanatory text and visible actions. Mobile menu headings accept downward swipe to dismiss; no interception of page scrolling, and TV uses visible focus/Back. Added controlled healthy-return and simulated interrupted-return regression assertions. Physical low-memory, audio overlap and swipe acceptance still required.

## Form 2.0 supersession and micro-surface acceptance
Earlier Mineral Jade references above are historical, not current requirements. DESIGN.md and design/tokens/colors.json govern all owned UI. UX-09 is Form 2.0 and UX-11 is a P0 gate for menus, dialogs, drawers, popovers, list states, focus, checkboxes, inputs, errors, toast, startup, keyboard and localization. Exercise all three themes with actual device captures, not only home screens; retain OS security UI, media colors, protocol identifiers and original artwork. No visual gate is closed by this source patch.
