<p align="center">
  <a href="https://sdev-ch.github.io/zacte/"><img src="docs/brand/zacte-repository.svg" width="540" alt="Zacte — Less noise. More choice."></a>
</p>

<h3 align="center">Your media. Your time. Your choice.</h3>

<p align="center">
  An open-source multimedia ecosystem for the screens you own.
</p>

<p align="center">
  <a href="https://github.com/sdev-ch/zacte/releases"><img height="20" src="https://img.shields.io/badge/version-0.1.5%20preview-48484A" alt="0.1.5 development preview"></a>
  <a href="LICENSE"><img height="20" src="https://img.shields.io/badge/license-AGPL--3.0--only-48484A" alt="Original code AGPL-3.0-only"></a>
  <a href="https://github.com/sdev-ch/zacte/actions/workflows/public-web-015.yml"><img height="20" src="https://github.com/sdev-ch/zacte/actions/workflows/public-web-015.yml/badge.svg?branch=release%2F0.1.5" alt="Web validation"></a>
  <a href="https://github.com/sdev-ch/zacte/actions/workflows/deploy-015-site.yml"><img height="20" src="https://github.com/sdev-ch/zacte/actions/workflows/deploy-015-site.yml/badge.svg?branch=main" alt="Website deployment"></a>
  <a href="https://github.com/sdev-ch/zacte/actions/workflows/preview-015.yml"><img height="20" src="https://github.com/sdev-ch/zacte/actions/workflows/preview-015.yml/badge.svg?branch=release%2F0.1.5" alt="Native preview and distribution gate"></a>
</p>

<p align="center">
  <a href="https://sdev-ch.github.io/zacte/"><strong>Website</strong></a> ·
  <a href="https://sdev-ch.github.io/zacte/#download"><strong>Download</strong></a> ·
  <a href="https://sdev-ch.github.io/zacte/player.html?showcase=1"><strong>Live demo</strong></a> ·
  <a href="#development">Documentation</a> ·
  <a href="https://github.com/sdev-ch/zacte/issues">Issues</a>
</p>

## About Zacte

**Zacte — Zap And Control Time & Entertainment** brings television, radio, films, podcasts and personal media together in an environment chosen by the user. Organize your own sources, watch or listen on the screen you prefer, and decide when to stop.

Zacte supplies tools, not a mandatory catalogue. No product-added advertising, imposed infinite feed or attention-based monetization. No mandatory Zacte account.

> Zacte does not seek to maximize time spent in its applications, but to maximize the value of the time users choose to spend there.

## Our vision / Notre vision

Zacte puts the user first: their choices, freedom, time, attention, well-being and privacy. It is not designed to create dependency or retain attention. Choose meaningful time with media, enjoy it, then stop when you decide. Media and network engineering serve a simple interface, never the other way around.

Zacte place l'utilisateur au centre : ses choix, sa liberté, son temps, son attention, son bien-être et sa vie privée. Il ne cherche ni à créer une dépendance ni à retenir l'attention. Le temps consacré aux médias doit être choisi et de qualité, puis chacun décide de s'arrêter. L'ingénierie média et réseau reste au service d'une interface simple.

## The ecosystem

| Product | Purpose | Platforms |
| --- | --- | --- |
| **Zacte Player** | Your media library, playback, guide and MultiView | Web, Android, Android TV, Windows |
| **Zacte Browser** | Browse, discover compatible media and hand it off to the Player | Android, Android TV; Windows in development |
| **Zacte Remote** | Control a paired screen from your mobile device | Android |
| **Zacte Connect** | Authorized local pairing, media handoff and private playback continuity between associated screens | Supported paired devices · Web sync preview |

Optional signal enhancement and stream diagnostics are part of Player. Private cross-device playback continuity is under development. See the [platform acceptance record](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/DEVICE-VALIDATION.md) for verified capabilities and remaining device tests.

## Get started

- **[Try the Web demo](https://sdev-ch.github.io/zacte/player.html?showcase=1)** — discover the interface with sample media, without installation.
- **[Open the full Web Player](https://sdev-ch.github.io/zacte/player.html)** — use your own compatible sources and library.
- **[Download native applications](https://sdev-ch.github.io/zacte/#download)** — select your platform; releases and checksums are available on [GitHub Releases](https://github.com/sdev-ch/zacte/releases).

**0.1.5 is a development preview.** Web updates and native installer publication have separate validation gates. The native publication badge includes licensing clearance; current build results, blocked distribution and exact revision links are documented in [Development and release status](docs/DEVELOPMENT-STATUS.md). Previously published installers remain available.

## Development

The active implementation is on [release/0.1.5](https://github.com/sdev-ch/zacte/tree/release/0.1.5). For development, check out that branch and follow its build instructions. The public source, build/install documentation and applicable notices remain available under the relevant licenses.

| Documentation | |
| --- | --- |
| [Architecture](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/ARCHITECTURE.md) | Components and system boundaries |
| [Build and development](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/DEVELOPMENT.md) | Source layout, development and release procedures |
| [Roadmap](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/RELEASE-0.1.5.md) | Milestones and acceptance gates |
| [Design system](DESIGN.md) | Form 2.0, typography, geometry and accessibility |
| [Security](SECURITY.md) | Security scope and reporting information |
| [Research foundations](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/research/ATTENTION.md) | Attention and user autonomy · [Français](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/research/ATTENTION.fr.md) |

[Contribution policy](CONTRIBUTING.md) · [Changelog](CHANGELOG.md) · [Quality and release evidence](docs/DEVELOPMENT-STATUS.md) · [Core product scope](docs/CORE-PRODUCT-FIRST.md)

[Playback synchronization guide](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/CONNECT-PLAYBACK-GUIDE.md) · [Live project status](https://sdev-ch.github.io/zacte/status.html)

External code contributions are not accepted at present. Ideas, feedback and ordinary bugs are welcome in [Issues](https://github.com/sdev-ch/zacte/issues), without a commitment to adoption; security reports follow [SECURITY.md](SECURITY.md) privately. See the [contribution policy](CONTRIBUTING.md). Existing license rights are unchanged.

## License and authorship

Copyright © 2026–2027 [AIO](https://aio.sdev.ch/). Newly licensed original code is distributed under [AGPL-3.0-only](LICENSE). Earlier grants and third-party licenses remain valid. Permissions outside the granted licenses may be negotiated separately with AIO for rights it holds.

[License policy](LICENSING-POLICY.md) · [Third-party notices](LICENSES/README.md) · [Copyright](COPYRIGHT.md) · [Brand policy](BRAND-POLICY.md) · [Creation evidence](PROVENANCE.md)

---

<p align="center">
  <strong>GO ZACTE.</strong><br>
  <sub>Human engineering · AI-assisted development · Open source</sub><br>
  <a href="https://aio.sdev.ch/"><img width="128" height="24" src="docs/brand/aio-contact.svg" alt="AIO — contact signature"></a>
</p>
