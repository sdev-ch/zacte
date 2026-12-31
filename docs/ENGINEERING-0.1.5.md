# Zacte 0.1.5 — engineering ledger
Owner direction: 2026-12-31. Status: development; not certified. Baseline: `977a1023355103f556c08fa3e0c598203364f47f`.
This ledger binds user reports to measurable acceptance. Source and runtime claims are separate. Code/docs in English; UI and public communication localized.

## Design and implementation contracts
| ID | Requirement | Implementation / current scope | Acceptance and evidence | State |
|---|---|---|---|---|
| UX-01 | Original Z at startup and throughout shell | branding/icons.json, scripts/brand-assets.cjs, web/brand/startup.svg, StartupMark.java, header brand | final paths match canonical, 720 ms finite motion, reduced motion static, no delayed readiness; capture TV/mobile/Web/Desktop | implemented in this lot; runtime pending |
| UX-02 | Premium ten-foot navigation | web/style.css, native dock; explicit focus and Back | all controls reachable, no clipped focus, three themes, FR/EN/RTL, 720p/1080p | partial |
| UX-03 | Familiar mobile gestures and rotation | panel gestures, Browser and Player | swipe + explicit close, normal list scroll, orientation retains media and tabs | partial |
| PLAY-01 | Seek, pause and replay | MainActivity, RemoteProtocol, Remote | TV D-pad and hardware media keys, +/-15 s, end, pause, unsupported live seek | implemented; physical pending |
| NET-01 | Preserve buffered playback during Wi-Fi loss | BufferContinuity, SessionCheckpoint, Media3 load policy | 1/3/10/30/120 s WAN and WLAN loss, measure stall, recovery latency and position error; no forced rebuild on progress | implemented; physical pending |
| NET-02 | Keep authorized cast and checkpoint | sessionItems, SessionCheckpoint | no sender action on reconnect; explicit pause/exit cancels; expired link gives useful error | implemented in RAM; persistent history pending |
| CON-01 | QR pairing, second screen and revocation | CompanionServer, RemoteActivity, Connect | add two screens, select remembered receiver, reject wrong receiver, revoke; no redundant dialogs | partial; Web integration failing |
| AUD-01 | Personal podcasts | core.js, app.js, native transport | direct audio URL, save, resume, replay, no automatic next; RSS and background audio not yet implemented | partial |
| BROW-01 | Source detection and handoff | Gecko Browser | extensionless MP4/HLS/TS, legitimate auth, redirects, orientation, cast acknowledgment | emulator lanes passed at baseline; physical pending |
| REL-01 | Complete deliverables | release workflows | APK/EXE/Web exact revision, all tests pass, device evidence and verified links | blocked |

## Network recovery design
A player session owns its original MediaItem and latest confirmed seekable VOD position. The decoder state is not the session state. Every second the watchdog samples actual position, buffer position, playback request and link state. Offline means no active link; unvalidated Internet is only a hint and cannot invalidate a healthy LAN stream. A link change must not clear a working buffer. A 25 s no-progress window triggers a fallback only when the network is present. Terminal transient errors use 1/2/4/30/60 s cadence; permanent errors and voluntary stop must not loop. Ten seconds of sustained playback re-arm the budget. Primary configured maximum buffer target 60 s, target bytes 40 MiB, secondary 25 s / 12 MiB; actual duration varies by bitrate and source. At 8 Mbit/s, 40 MiB holds at most about 42 s of payload before overhead. No claims of measured superiority. See [cast recovery](CAST-RECOVERY-0.1.5.md).

## Brand motion details
Exact path data from the original two-hook brand; no new logo. SVG uses two independent transforms and a disappearing neutral offset stroke for simulated depth, not a 3D engine. Android uses equivalent Canvas drawing, with a monotonic clock and no continuous animation after 720 ms. The native easing is cubic-out; Web uses a cubic Bezier curve. Readiness can interrupt both; no splash minimum. The static launcher vectors remain unchanged. No telemetry, external fonts or animation dependency introduced.

## Evidence baseline (not the new commit)
[Actions run 52965107349](https://github.com/sdev-ch/zacte/actions/runs/52965107349): Player build, Browser build and smoke (35/36/TV), Windows Player, Android Remote and receiver passed. Release publication skipped.
- Player mobile runtime: local WebM first frame not rendered (job 163988165887).
- Player TV runtime: expected 96, actual 112 (job 163988165953); investigate dimension assertion against 56 dp charter; never relax without checking focus and actual control geometry.
- Connect Web: launch button blocked by already-open dialog (job 163987169227); reproduce event binding and actual user click.
- Physical TV WAN/WLAN recovery: no evidence yet. No performance or quality certification.

## Definition of done
Every change records exact commit, platform, scenario, expected/actual, logs or screenshot, result and open risks. Test source logic, build, integration, physical use and distribution separately. Do not promote previews with open P0 functional failures. New UX work must preserve commands and accessibility. Do not substitute a mockup for real screenshots. Benchmark other products under identical network/media/device conditions before making superiority claims.

## Regression triage — 2026-12-31
[Run 52967836753](https://github.com/sdev-ch/zacte/actions/runs/52967836753): build lanes passed; publication skipped. Four runtime failures remain. Connect UI harness assigned a function as the result of page.evaluate; switch to a block returning undefined and assert dialog closed before the real click, then open after it. TV dock assertions now reflect owner-approved 56 dp targets and vertical metadata/transport layout; retain geometry, accessible labels and real navigation assertions. Local WebM first frame failure remains unresolved: add decoder state, suppression reason, error, surface dimensions and attachment/focus diagnostics without weakening the first-frame assertion. Android 15 Browser input injection failure remains unresolved. Multiview center retains drawer behavior; single seekable playback retains transport behavior. Renderer replacement uses the stored checkpoint and playback intent when available. New run required; no gates closed by this edit.

### PLAY-01 / NET-02 — transport continuity during decoder failure
Preserve confirmed VOD duration as well as position. During a transient failure the timeline stays visible when a valid prior VOD duration exists; a user seek updates the in-memory checkpoint even if the decoder cannot seek yet. Explicit pause cancels automatic retries; the play/pause icon reflects session intent. Ended playback and permanent errors stop the retry intent. Actual live timelines do not inherit VOD metadata. Tests cover duration survival/reset and live transition; physical interruption, queued seek and pause acceptance still required.

## Status 2026-12-31 — UX and workflow
[Run 52972730295](https://github.com/sdev-ch/zacte/actions/runs/52972730295): 10 successful jobs, suite failed, publish skipped. Both Android Player instrumented lanes, Browser Android 15/16/TV, Windows, Remote and receiver passed. Connect Web real WebRTC Chromium and Firefox passed within suite; next failure was pulse_browser.py:124, stale all-caps wordmark assertion after intentional official Zacte name change. Replace with exact DOM text and logo source assertion. Do not mark earlier intermittent failures permanently closed. Physical recovery and full visual acceptance remain open.
UX-03: mobile home now exposes Podcasts directly and reduces destination-card height; secondary sheet groups all six existing destinations, includes expanded/current semantics and returns focus on dismissal. Preserve five primary buttons and all previous destinations. Tests assert exact destination set, explicit dismissal and navigation. Visual proof pending.
MAC-01: planned user-controlled workflows for Browser and Player, not part of 0.1.5 release gate. See [design proposal](NAVIGATION-WORKFLOWS.md).

## Public Web and source boundary — 2026-12-31
Owner decision: only the Android Player TV/Mobile testing editions retain the optional provider reference catalog. It is packaged in Android assets, supplied via the trusted local bridge; Web, public demo and Windows ship no provider list or external HLS preset. User-entered playlists, media and XMLTV remain supported; previous user data is not silently deleted. Demo uses original local clips and isolated fictional data. Routines remain parked (MAC-01). Public landing and web preview have independent validation and deployment workflow; native release certification is still separate. Latest prior run 53011361267: ten successful jobs, WebView suite failure on async menu close assertion, publish skipped. Physical Connect and UI acceptance remain open.

### Publication correction — 2026-12-31
Runs [53014713494](https://github.com/sdev-ch/zacte/actions/runs/53014713494) and [53014713618](https://github.com/sdev-ch/zacte/actions/runs/53014713618) stopped before public deployment: the new source-boundary check found legacy provider hyperlinks in the landing About dialog. Removed these references and replaced them with actual software dependency credits. The check now traverses staged public text assets (excluding vendor/design/screenshots) and is shared by Windows packaging. Connect Web Chromium/Firefox passed in the failed Web run. No new public deployment or binary certification yet. Re-run the existing gates; do not bypass them.

The follow-up source scan covered all 26 tracked public HTML/JS/JSON media-reference files and found one final external test link in `site/test-media.html`. Replaced it with the second bundled original clip. The Android-only reference catalog is unchanged. Publication still requires CI and exact public build verification.

### Regression: personal playlist import — 2026-12-31
[Web run 53028342035](https://github.com/sdev-ch/zacte/actions/runs/53028342035) confirmed staging without provider references, real Chromium/Firefox Connect tests, and progressed through landing and actual demo playback. It failed at manual playlist import because the success notification still used the removed WebTV-only variables. Remove that stale reference without reintroducing provider-specific filters. Acceptance now uses the actual import form, checks success feedback and persisted personal library after reload, and rechecks absence of provider selectors. New run required; no publication asserted.

### Demo lifecycle / CSP — 2026-12-31
[Web run 53028753699](https://github.com/sdev-ch/zacte/actions/runs/53028753699) passed staged source boundary and real WebRTC on both engines. The personal playlist import, success toast and persisted library assertions passed. Reload failed at a string-based Playwright predicate under strict script CSP. Keep CSP unchanged; use explicit function predicates. Static review also found the demo query survived Exit, so reloading could start a new demo instead of restoring the personal library. Remove only the demo/showcase query parameters on exit, preserve origin, route, other parameters and fragment. Test exact URL cleanup, actual reload and non-demo restored library. Offline standalone fallback cannot reload a set_content document and is not evidence of hosted persistence. Revalidate both Web and native suites; no release claim.
