<div align="center">
<img src="docs/brand/zacte-repository.svg" alt="Zacte — LESS NOISE. MORE CHOICE." width="960">
<p><strong>GO ZACTE.</strong></p>
<p><a href="https://sdev-ch.github.io/zacte/">Website</a> · <a href="https://sdev-ch.github.io/zacte/#download">Downloads</a> · <a href="https://github.com/sdev-ch/zacte/releases">Releases</a> · <a href="https://github.com/sdev-ch/zacte/tree/release/0.1.5">Active development</a></p>
</div>

<div align="center">
<a href="https://aio.sdev.ch/"><img src="docs/brand/aio-badge.svg" height="32" alt="Engineered by AIO"></a>
<br>
<a href="https://github.com/sdev-ch/zacte/actions/workflows/public-web-015.yml"><img src="https://github.com/sdev-ch/zacte/actions/workflows/public-web-015.yml/badge.svg?branch=release%2F0.1.5" alt="0.1.5 Web validation"></a>
<a href="https://github.com/sdev-ch/zacte/actions/workflows/deploy-015-site.yml"><img src="https://github.com/sdev-ch/zacte/actions/workflows/deploy-015-site.yml/badge.svg?branch=main" alt="Public website deployment"></a>
<a href="https://github.com/sdev-ch/zacte/actions/workflows/preview-015.yml"><img src="https://github.com/sdev-ch/zacte/actions/workflows/preview-015.yml/badge.svg?branch=release%2F0.1.5" alt="Native preview including distribution clearance"></a>
<br>
<a href="LICENSE"><img src="https://img.shields.io/badge/original%20code-AGPL--3.0--only-48484A?style=flat-square" alt="Original code AGPL-3.0-only"></a>
<a href="https://github.com/sdev-ch/zacte/releases"><img src="https://img.shields.io/badge/version-0.1.5%20preview-48484A?style=flat-square" alt="0.1.5 development preview"></a>
</div>


## Your media, your choice

Zacte is a Swiss-developed, open-source multimedia ecosystem by AIO. It brings personally selected television, radio, films, local media and compatible online sources together across screens. The TV can be a shared place for intentional entertainment, and the phone a communication tool and remote control. The user chooses what to see, listen to, filter, skip, pause or stop.

No advertising added by Zacte, no imposed infinite feed, no monetization of user attention. Filters and family preferences belong to the user, not to the software. We support interoperability and transparent engineering rather than another closed entertainment platform.

| Product | Purpose |
| --- | --- |
| **Zacte Player** | Personal TV, radio, local media, guide and multiview on Android, Android TV, Windows and web |
| **Zacte Browser** | Android GeckoView, media detection and independent playback, compatible direct-link handoff, optional network ad filtering and encrypted DNS; physical acceptance pending |
| **Zacte Remote** | Control a paired TV or Windows player, browse channels and select playback |
| **Zacte Connect / Cast** | Authenticated LAN pairing and compatible direct media handoff; desktop browser extension |
| **Zacte Signal** | Optional audio/video profiles and playback diagnostics |

## Downloads — 0.1.5 development preview

[Choose your platform](https://sdev-ch.github.io/zacte/#download) · [Open Web Player](https://sdev-ch.github.io/zacte/player.html) · [Try the demo](https://sdev-ch.github.io/zacte/player.html?showcase=1)

The Web Player is updated independently of native installers. The [previous validated native preview](https://github.com/sdev-ch/zacte/releases/tag/v0.1.5-preview-31a1960a0c3c) remains available; new native publication requires the license clearance. [Historical releases](https://github.com/sdev-ch/zacte/releases) retain their original filenames and licenses.

## Development status — separate gates

The active development branch is [release/0.1.5](https://github.com/sdev-ch/zacte/tree/release/0.1.5). The native preview badge includes the final distribution gate; it is not just a compiler badge.

| Verified run | Result |
| --- | --- |
| [Web validation](https://github.com/sdev-ch/zacte/actions/runs/53212502430) | Passed |
| [Public website deployment](https://github.com/sdev-ch/zacte/actions/runs/53212585488) | Passed |
| [Native build and test suite](https://github.com/sdev-ch/zacte/actions/runs/53212502490) | All 12 technical jobs passed; publication failed on missing reviewed component-license and corresponding-source inventory. |
| [Legacy main workflow](https://github.com/sdev-ch/zacte/actions/runs/53209118366) | Failed in historical Web acceptance (`nova_browser.py`); Android and Windows jobs passed. |

These are results for the tested revision [061b240](https://github.com/sdev-ch/zacte/commit/061b240cb1bb4949a34f1523731aeaedfaa94d81) (legacy run is a separate historical revision). The badges above are live workflow states and can change. Existing validated installers remain available. No distribution clearance is claimed or bypassed. [Legacy workflow status](https://github.com/sdev-ch/zacte/actions/workflows/build.yml).

## Product charter and engineering

**Permanent visual reference:** [Zacte Design System](DESIGN.md) · [canonical color tokens](design/tokens/colors.json) · [contributor instructions](AGENTS.md). The monochrome system with restrained functional green supersedes earlier visual directions; existing binaries and artwork are not yet certified against it.


[System scope and commitments](docs/PROJECT.md) · [Quality gates and evidence](docs/QUALITY-GATES.md) · [Distribution contract](docs/DISTRIBUTION.md) · [Migration ledger](docs/MIGRATION.md) · [Security](SECURITY.md)

Zacte is designed around explicit media choice rather than engagement. The products share a compatibility and acceptance contract, but browser observation, native decoding, and receiver confirmation remain independently tested stages.

## Engineering and licenses

[Architecture](docs/ARCHITECTURE.md) · [Development](docs/DEVELOPMENT.md) · [Release history](CHANGELOG.md) · [Active development](https://github.com/sdev-ch/zacte/pull/10).

Current original development is newly licensed under AGPL-3.0-only; historical Apache/GPL grants and third-party notices remain valid. See [licensing scope](LICENSES/README.md).

<div align="center"><sub>Human engineering · AI-assisted development · Open source</sub></div>




## Authorship and licensing

© 2026–2027 **[AIO](https://aio.sdev.ch/)** — [aio@sdev.ch](mailto:aio@sdev.ch). Original code newly licensed under [AGPL-3.0-only](LICENSE); earlier grants remain valid. [Attribution](COPYRIGHT.md) · [Licensing policy](LICENSING-POLICY.md) · [Brand identification](BRAND-POLICY.md) · [Creation evidence](PROVENANCE.md).


## Core product first (owner decision 2027-01-01)
See [core scope and distribution decision](docs/CORE-PRODUCT-FIRST.md). Local Connect and base applications take precedence; VPN and commercial hardware are deferred, with the laboratory branch preserved. No weakening of AGPL, corresponding-source, graphical or distribution gates.
