# Zacte — Zap And Control Time & Entertainment

**THE END OF ENDLESS. · THE RIGHT TO ZAP.**

The project previously called Zapnoria is transitioning to **Zacte**, with GeckoView as the sole target browser engine. The current technical version remains 0.1.4. Follow the [active Zacte development branch](https://github.com/sdev-ch/zapnoria/tree/feature/gecko-streams), [English manifesto](https://github.com/sdev-ch/zapnoria/blob/feature/gecko-streams/docs/MANIFESTO.md), [French manifesto](https://github.com/sdev-ch/zapnoria/blob/feature/gecko-streams/docs/MANIFESTO.fr.md), and [migration status](https://github.com/sdev-ch/zapnoria/pull/10). The GNU GPLv3 transition applies to new original contributions on that branch; the published Apache-2.0 baseline and existing licenses remain unchanged.

[Download the previously validated GeckoView Browser APK](https://github.com/sdev-ch/zapnoria/releases/download/v0.1.4-gecko-physical-f03ac614/Zapnoria-0.1.4-GeckoView-Browser.apk) (legacy name; emulator smoke passed, physical test pending).

---

## Historical Zapnoria documentation and downloads

<div align="center">
<img src="web/icon.svg" width="96" height="96" alt="Zapnoria">
<h1>Zapnoria</h1>
<p><strong>Your web. Your media. Your screen.</strong></p>
<p>Personal television, media discovery and local casting in one open-source suite.</p>
<p><a href="https://sdev-ch.github.io/zapnoria/">Website</a> · <a href="https://sdev-ch.github.io/zapnoria/player.html?showcase=1">Try the player</a> · <a href="https://github.com/sdev-ch/zapnoria/releases">Download</a> · <a href="https://sdev-ch.github.io/zapnoria/docs/">Documentation</a> · <a href="docs/README.fr.md">Français</a></p>
<p><a href="https://github.com/sdev-ch/zapnoria/actions"><img alt="CI status" src="https://github.com/sdev-ch/zapnoria/actions/workflows/build.yml/badge.svg?branch=main"></a> <a href="https://github.com/sdev-ch/zapnoria/releases"><img alt="Published release" src="https://img.shields.io/github/v/release/sdev-ch/zapnoria?include_prereleases"></a> <a href="LICENSE"><img alt="Apache 2.0" src="https://img.shields.io/badge/license-Apache--2.0-137A70"></a></p>
<a href="https://sdev-ch.github.io/zapnoria/player.html?showcase=1"><img src="https://sdev-ch.github.io/zapnoria/screenshots/Zapnoria-Prism-MultiView.png" alt="Zapnoria Web MultiView acceptance capture" width="92%"></a>
</div>

## The suite

| Product | Platform | Purpose |
| :--- | :--- | :--- |
| Player | Android TV, Android, Windows, Web | Live TV, radio, local media, guide, MultiView |
| Browser | Android | Discover compatible media, cast and add TV/radio sources |
| Cast | Chrome desktop | Send a direct media link to a paired receiver |
| Remote | Android | Control TV or Windows, browse channels and select audio |
| Signal | Player | Optional audio/video profiles and stream diagnostics |

No account, subscription or advertising supplied by Zapnoria. Bring your own authorized media. Direct-source compatibility, decoder capacity, network and provider rights determine playback. No universal Chromecast/DRM compatibility.

## Get started

1. [Download the latest published preview](https://github.com/sdev-ch/zapnoria/releases). Use matching builds for Player, Browser, Remote and Cast.
2. Install Player. For a TV/PC receiver, open **Settings → Connected devices** and display the QR and connection code.
3. Scan with Browser or Remote; in Chrome Cast, enter the five-character screen code and confirm the matching number and press **Connect**. Keep the code private. Devices need the same private network.
4. Open [the reference media page](https://sdev-ch.github.io/zapnoria/test-media.html) in Browser or Chrome, select a direct source and confirm on the receiving screen.

| TV profile | Mobile profile |
|---|---|
| <img src="https://sdev-ch.github.io/zapnoria/screenshots/Zapnoria-Pulse-TV-Library.png" alt="TV profile test capture" width="100%"> | <img src="https://sdev-ch.github.io/zapnoria/screenshots/Zapnoria-Pulse-Mobile-Portrait.png" alt="Mobile profile test capture" width="100%"> |

*Gallery: automated Web/profile captures, not photographs of native devices.*

## Documentation

| Start here | Engineering |
|---|---|
| [User guide & troubleshooting](https://sdev-ch.github.io/zapnoria/docs/) | [Architecture and security](docs/ARCHITECTURE.md) |
| [Browser guide](docs/BROWSER.md) | [Development and release checks](docs/DEVELOPMENT.md) |
| [Chrome extension](extension/README.md) | [Release history](CHANGELOG.md) |
| [Report a problem](https://github.com/sdev-ch/zapnoria/issues) | [CI results](https://github.com/sdev-ch/zapnoria/actions) |

Current source: **0.1.4**. A preview is not a stable signed store release. CI includes browser, Android build/lint/unit and emulator runtime checks, Windows packaging and exact deployment verification. Physical testing remains a separate gate. Report device model, OS, preview tag, reproduction steps and redacted diagnostics; never include IPTV credentials or pairing codes.

## License and acknowledgements

Apache-2.0. AndroidX/Media3, Chromium/WebView, Electron, HLS.js, ZXing, qrcode-generator, XMLTV and other dependencies retain their own licenses. Thanks to GitHub and the open-source communities. No affiliation with external providers.

<div align="center"><a href="https://aio.sdev.ch/"><img src="web/aio-logo.svg" width="48" alt="AIO"></a><br><sub>AIO · Human engineering · AI-assisted development · Open source</sub></div>

### Preview 4: simpler local connection
Chrome Cast: open the receiving Player's Connected devices screen, enter its five-character locator, compare the six-digit verification number and approve on the receiver. No phone, QR camera or LAN-wide scan is required. QR pairing remains available for Browser and Remote. See [pairing and test guide](docs/PREVIEW-4.md).

### Shield — optional Browser protection (Preview 5 candidate)
Local domain filtering and a per-site pause, plus guidance for Android Private DNS. [Shield guide](docs/SHIELD.md). No promise of blocking all advertising; no modification of protected media or access restrictions.

### Browser UX — Preview 7 candidate
Compact tabs, playback diagnostics, fullscreen, known-ad redirect filtering, automatic media detection and a searchable local catalogue with durable page references. MPEG-TS/FLV and DASH receiver engines added for Web/Windows; physical playback remains to be validated. [Browser guide](docs/BROWSER-UX.md). Physical acceptance pending.
