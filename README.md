<div align="center">
<img src="web/zacte-banner.svg" alt="Zacte — The end of endless. The right to zap." width="960">
<p><strong>Zap And Control Time &amp; Entertainment</strong></p>
<p><strong>THE END OF ENDLESS. · THE RIGHT TO ZAP.</strong></p>
<p>Your time. Your attention. Your entertainment.</p>
<p><a href="https://sdev-ch.github.io/zacte/">Website</a> · <a href="https://sdev-ch.github.io/zacte/downloads.html">Downloads</a> · <a href="https://github.com/sdev-ch/zacte/releases">All releases</a> · <a href="https://github.com/sdev-ch/zacte/blob/feature/gecko-streams/docs/MANIFESTO.md">Manifesto</a> · <a href="https://github.com/sdev-ch/zacte/blob/feature/gecko-streams/docs/MANIFESTO.fr.md">Français</a></p>
</div>

## Your media, your choice

Zacte is a Swiss-developed, open-source multimedia ecosystem by AIO. It brings personally selected television, radio, films, local media and compatible online sources together across screens. The TV can be a shared place for intentional entertainment, and the phone a communication tool and remote control. The user chooses what to see, listen to, filter, skip, pause or stop.

No advertising added by Zacte, no imposed infinite feed, no monetization of user attention. Filters and family preferences belong to the user, not to the software. We support interoperability and transparent engineering rather than another closed entertainment platform.

| Product | Purpose |
| --- | --- |
| **Zacte Player** | Personal TV, radio, local media, guide and multiview on Android, Android TV, Windows and web |
| **Zacte Browser** | Android GeckoView browser, media observation and navigation; experimental manually selected direct-link handoff; automatic selection and receiver hardware tests pending |
| **Zacte Remote** | Control a paired TV or Windows player, browse channels and select playback |
| **Zacte Connect / Cast** | Authenticated LAN pairing and compatible direct media handoff; desktop browser extension |
| **Zacte Signal** | Optional audio/video profiles and playback diagnostics |

## Downloads — 0.1.4 previews

Previous public binaries remain unchanged and retain their original filenames. They are development previews, not stable store releases.

| Product | Direct download |
| --- | --- |
| Browser (GeckoView) | [ARM64 public APK — 118.4 MB](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-zacte-browser-arm64-581294e9/Zacte-0.1.4-GeckoView-Browser-arm64.apk) · [previous public universal APK — 562 MB](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-gecko-physical-f03ac614/Zapnoria-0.1.4-GeckoView-Browser.apk) · [checksum](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-zacte-browser-arm64-581294e9/SHA256SUMS.txt) |
| Player | [Android/TV APK](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-preview.8/Zapnoria-0.1.4-Android-Preview.apk) |
| Remote | [Android APK](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-preview.8/Zapnoria-0.1.4-Remote-Preview.apk) |
| Windows Player | [Setup](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-preview.8/Zapnoria-0.1.4-Windows-x64-Setup.exe) · [Portable](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-preview.8/Zapnoria-0.1.4-Windows-x64-Portable.exe) |
| Cast | [Chrome ZIP](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-preview.8/Zapnoria-0.1.4-Chrome-Extension.zip) |
| Web Player | [Open player](https://sdev-ch.github.io/zacte/player.html) |

GeckoView is the sole target browser engine, not the scope of the entire project. The branded GeckoView ARM64 package now measures 118.4 MB (78.9% smaller than the universal APK); [build and x86_64 emulator smoke passed](https://github.com/sdev-ch/zacte/actions/runs/52387317985). [Public ARM64 preview](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-zacte-browser-arm64-581294e9/Zacte-0.1.4-GeckoView-Browser-arm64.apk). The ARM64 preview is published with checksum and source archive; physical device acceptance and branded Player/Remote releases remain separate gates. Existing Player and Remote interoperability is preserved.

## Product charter and engineering

[System scope and commitments](docs/PROJECT.md) · [Quality gates and evidence](docs/QUALITY-GATES.md) · [Distribution contract](docs/DISTRIBUTION.md) · [Migration ledger](docs/MIGRATION.md) · [Security](SECURITY.md)

Zacte is designed around explicit media choice rather than engagement. The products share a compatibility and acceptance contract, but browser observation, native decoding, and receiver confirmation remain independently tested stages.

## Engineering and licenses

[Architecture](docs/ARCHITECTURE.md) · [Development](docs/DEVELOPMENT.md) · [Release history](CHANGELOG.md) · [Active development](https://github.com/sdev-ch/zacte/pull/10).

The existing main baseline remains Apache-2.0. New original contributions on the Zacte development branch use GNU GPL-3.0-or-later; preserve inherited and third-party terms. [Licensing scope](https://github.com/sdev-ch/zacte/blob/feature/gecko-streams/LICENSES/README.md). All claims distinguish tested functions from planned work.

<div align="center">

[![Continuous improvement](https://img.shields.io/badge/continuous-improvement-25D366?style=flat-square)](https://github.com/sdev-ch/zacte/pulls)
[![Build](https://github.com/sdev-ch/zacte/actions/workflows/build.yml/badge.svg?branch=main)](https://github.com/sdev-ch/zacte/actions)
[![License](https://img.shields.io/badge/license-Apache--2.0%20%7C%20GPLv3%20transition-25D366?style=flat-square)](https://github.com/sdev-ch/zacte/blob/feature/gecko-streams/LICENSES/README.md)
[![Status](https://img.shields.io/badge/status-0.1.4%20preview-25D366?style=flat-square)](https://github.com/sdev-ch/zacte/releases)

<a href="https://aio.sdev.ch/"><img src="web/aio-green.svg" width="46" alt="AIO"></a>

<sub>Human engineering · AI-assisted development · Open source</sub>
</div>
