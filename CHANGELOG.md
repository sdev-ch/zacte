# Changelog

## 0.1.4 Preview 8 — development candidate
- Passive WebView request observation and available response metadata; classify media candidates, distinguish MSE from explicitly encrypted media, filter known fragments and failed requests.
- Shared Browser/Remote DNS-SD picker for active receivers and first-Cast continuation after pairing; TV/Windows service announcement.
- Request-correlated Cast playback status over the existing encrypted local protocol, with legacy compatibility. New tests and physical validation required. Google Cast Connect launch and native session mirroring are not yet implemented.


## 0.1.4 Preview 7 — Browser UX and compatibility candidate
- Automatic direct and browser-only media detection, fullscreen, searchable local catalogue (film, series, video, audio, live TV), durable page references and manual source refresh.
- MPEG-TS/M2TS/MTS, FLV and additional media extensions plus declared MIME recognition; no observed TS/fMP4 segments promoted as streams.
- Web/Windows bundle mpegts.js and dash.js. Actual provider playback and physical Cast remain unverified; no DRM bypass.
- Compact Android browser bars, flat icons, page progress, temporary status messages, six in-memory tabs with a single active WebView and explicit long-press link opening.
- Allow about:blank embedded frames, block new-window requests and known advertising-domain navigation through local Shield; default local protection for new installations, preserve existing opt-out.
- Playback diagnostics and user-initiated external-browser fallback. Direct compatible permanent video watch list saved locally in Browser, replay on the paired Player through the existing authenticated Cast command.
- Keep prior decoding, DNS, casting and release gates. No claim of universal streaming-site compatibility or background tab playback.

## 0.1.4 Preview 6 — Browser-only network layer
- Optional AdGuard DNS-over-HTTPS using an in-process loopback CONNECT proxy and AndroidX WebKit ProxyController; no system DNS changes or VPN. TLS remains end-to-end. Local Shield remains independent.
- Persistent Browser DNS opt-in, explicit unsupported/failure state, no automatic fallback for proxy DNS requests. HTTPS port 443 public domain destinations only while enabled.
- Bounded concurrent tunnels, private address rejection, transport unit tests and real WebView proxy-routing instrumentation. Public DNS provider availability and physical playback must still be checked.

## 0.1.4 Preview 5 — Shield candidate
- Optional Browser-local conservative advertising/tracking host filtering, separate categories, session-only site pause, session counter and persistent opt-in preferences. No remote filter lookups or browsing history in Shield.
- Android Private DNS guidance and hostname copy action; no programmatic DNS override, VPN or proxy. System DNS remains controlled by the user.
- Unit tests and actual WebView fixture test for blocked/allowed resources and site pause. Existing real video and pairing tests retained.

## 0.1.4 Preview 4 — local screen connection and Browser decoding
- Five-character private IPv4 locator and explicit receiver-side approval of a matching six-digit verification number. Ephemeral P-256 key agreement and AES-GCM protect delivery of the existing pairing secret. Same local network, no general network scanning. QR and full-code fallback remain.
- Android and Windows receiver integration, Chrome connection page, native and desktop protocol tests, updated installation guides.
- Browser instrumentation adds a delayed same-origin embedded HTML5 player with a generated moving H.264/AAC fixture and asserts actual video decoding/time progress and exact selected source detection. No third-party streaming site coverage claimed.
- Retain all prior release gates and immutable preview tags.

### 0.1.4 Preview 3 — QR regression repair
- Share the TV QR encoder with regression tests, using compact alphanumeric payloads, four-module quiet zone and M error correction. Verify fixed and random secrets by real ZXing image detection and decoding. The authenticated protocol and all mandatory tests remain unchanged. This does not implement short-code LAN discovery; that remains a separate feature.

## 0.1.4 Preview 2 — physical-test repair candidate
- Clear previous media and shutter before tuning.
- Explicit receiver pairing for Chrome and visible QR/text for Browser/Remote; encrypted local pairing persistence.
- Broaden eligible discovery and add reference media page; no universal provider support.
- Dedicated Connected devices settings tab, unified translucent credits, revised landing and structured documentation.
- Keep mandatory CI and physical acceptance distinct.

## 0.1.4 — One media universe (preview candidate)
- Integrate Browser, Cast and Windows Remote with Android TV and Android player.
- Prioritize the selected HTML5 media source; confirmed TV/radio library additions.
- New responsive suite landing and unified downloads, including Browser APK and Chrome ZIP.
- Retain mandatory native HLS/zapping, MultiView, Remote, Browser and Web/Windows checks; verify the deployed revision and complete release assets.
- Preserve original playback by default, optional resource-aware Signal, and previous public releases.


## 0.1.1 — PRISM candidate

- Real web/Windows 1/2/4-view, selected audio, active-pane zapping, resource cleanup.
- Glass player, side drawer, theme-aware creator signature, reduced motion support.
- Version alignment, complete-release discovery and guarded emulator infrastructure retry.
- Public binaries remain gated on the exact commit passing CI. See docs/PRISM.md.

## 0.1.0 — PULSE candidate

- Device-specific TV and phone profiles, native channel drawer, remote shortcuts and experimental 2/4-view.
- Android encrypted playlist retention, optional private credential persistence, settings PIN and seven configuration tabs.
- Radio and native local media; mobile playback gestures and adaptive layout.
- Separate core locale dictionaries and new angular Z identity. Existing public releases retained.
- Candidate validation is required; see [PULSE](docs/PULSE.md).

## 0.1.0 — Aurora, consolidated pre-release candidate

- Retains the previous local Aurora prototype: responsive web/TV/mobile UI, demo, themes, sounds, Xtream live and movies, HTTP Basic playlist import, M3U, XMLTV, private sessions, encrypted vault, favorites, history and channel management.
- English default, French UI catalog and native Android string resources; runtime language switch.
- Imported configurations and restored vault sources remain private; credential-like URLs are excluded from plain persistence/export. Native fetch blocks HTTPS downgrade and reports HTTP status; Basic redirects remain rejected.
- Unified version 0.1.0, Android versionCode 3. Local preview labels 0.1.1 are not public releases.
- Repository documentation, explicit local acceptance gates, GitHub Pages manual deployment and draft signed release.
- No verified native APK or live stream validation in this environment. See docs/AUDIT.md.

### Windows distribution consolidation (still 0.1.0, unpublished)

- Dedicated Electron desktop shell using the shared web UI, English/French native menus and keyboard shortcuts.
- Assisted NSIS offline installer and portable x64 packaging, icon, shortcuts and uninstaller configuration.
- Bounded native desktop playlist/API import, Basic HTTPS only, same-origin redirects, restricted IPC.
- Windows CI build and install/launch/uninstall smoke script; draft release assets, hashes and signature report.
- Static download hub generator, double-click preview and Windows acceptance documentation.
- No Windows binary or native test result claimed.

### NOVA preview (same 0.1.0)
- Separate animated landing and actual shared Web player; no custom DNS.
- Add interactive theme controls, optional sound, AIO attribution, provider integration invitation.
- Add real original WebM sample loops, optional Mux HLS test and local video files.
- Add Swiss source references, country XMLTV GZIP selector, bounded on-demand filtering, core translations in nine additional languages.
- Retain existing features and native entrypoints; stage Pages separately and test before deployment.

- NOVA: Arabic language selector uses 🇲🇦 MA (Morocco) on the landing page and player. CI now checks the exact deployed revision and public landing, player and demo media over HTTPS.

- Integrated the official AIO vector logo across the landing page, player, documentation and download portal; added reduced-motion-aware animation.
- Added opt-in CI publication of a public preview release with platform binaries and checksum manifests; kept stable release signing gates.

### NOVA — quiet credits and Swiss WebTV
- Original AIO vector paths embedded in theme-aware About controls, with no prominent brand placement.
- Credits for technologies, resource catalogs and GitHub hosting.
- Optional Swiss-provider WebTV preset, filtered to HTTPS/non-DASH entries in the browser; actual playback remains provider-dependent.
- Immutable second public preview tag, app version unchanged.
