<div align="center"><img src="docs/brand/zacte-repository.svg" width="960" alt="Zacte — LESS NOISE. MORE CHOICE."></div>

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

# Zacte

**Zap And Control Time & Entertainment.** An open-source suite for chosen entertainment, built by AIO. **GO ZACTE. — LESS NOISE. MORE CHOICE.** Choose your media, keep what matters, stop whenever you want.

## 0.1.5 — development preview

**Permanent visual reference:** [Zacte Design System](DESIGN.md) · [canonical color tokens](design/tokens/colors.json) · [contributor instructions](AGENTS.md). The monochrome system with restrained functional green supersedes earlier visual directions; existing binaries and artwork are not yet certified against it.

Zacte Player is a personal media centre in TV, Desktop, Mobile and Web editions: IPTV, web radio, compatible VOD, M3U/XMLTV, personal media files and compatible local media addresses. [Product vision and future directions](docs/PRODUCT-VISION.md).
Zacte Browser (phone, TV and PC target), Zacte Player (phone, TV, PC and web), Zacte Remote and authenticated local Zacte Connect. Pair once, choose a screen. No mandatory account, no product-added advertising and no infinite feed. Public Chrome/Brave extensions are retired for this milestone. Historical 0.1.4 downloads remain available.

[Roadmap and acceptance gates](docs/RELEASE-0.1.5.md) · [Suite manifest](suite.json) · [Public releases](https://github.com/sdev-ch/zacte/releases) · [Website](https://sdev-ch.github.io/zacte/) · [AIO](https://aio.sdev.ch/)

The 0.1.5 branch provides development previews, not a certified stable release. Zacte Browser Desktop for Windows is not yet available. Zacte Browser TV has a separate development build; physical-device acceptance remains open. See LICENSE and LICENSES for component licensing and attribution.

## Development status — separate gates

The active development branch is [release/0.1.5](https://github.com/sdev-ch/zacte/tree/release/0.1.5). The native preview badge includes the final distribution gate; it is not just a compiler badge.

| Verified run | Result |
| --- | --- |
| [Web validation](https://github.com/sdev-ch/zacte/actions/runs/53212502430) | Passed |
| [Public website deployment](https://github.com/sdev-ch/zacte/actions/runs/53212585488) | Passed |
| [Native build and test suite](https://github.com/sdev-ch/zacte/actions/runs/53212502490) | All 12 technical jobs passed; publication failed on missing reviewed component-license and corresponding-source inventory. |
| [Legacy main workflow](https://github.com/sdev-ch/zacte/actions/runs/53209118366) | Failed in historical Web acceptance (`nova_browser.py`); Android and Windows jobs passed. |

These are results for the tested revision [061b240](https://github.com/sdev-ch/zacte/commit/061b240cb1bb4949a34f1523731aeaedfaa94d81) (legacy run is a separate historical revision). The badges above are live workflow states and can change. Existing validated installers remain available. No distribution clearance is claimed or bypassed. [Legacy workflow status](https://github.com/sdev-ch/zacte/actions/workflows/build.yml).

## Research and design foundations

Zacte does not seek to maximize time spent in its applications, but to maximize the value of the time users choose to spend there.

[Scientific evidence (EN)](docs/research/ATTENTION.md) · [Fondements scientifiques (FR)](docs/research/ATTENTION.fr.md) · [Evaluation protocol](docs/research/EVALUATION.md).

## Authorship and licensing

© 2026–2027 [AIO](https://aio.sdev.ch/) · [aio@sdev.ch](mailto:aio@sdev.ch). Original code newly licensed under [AGPL-3.0-only](LICENSE). Earlier grants and third-party notices remain valid. [Attribution](COPYRIGHT.md) · [Policy](LICENSING-POLICY.md) · [Brand](BRAND-POLICY.md) · [Creation evidence](PROVENANCE.md).
