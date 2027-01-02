<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Quality gates — Zacte 0.1.4

## Evidence ledger, 2026-12-28
- [Public suite and website](https://github.com/sdev-ch/zacte/actions/runs/52321481217): web, Windows, Android, 10 runtime groups and Pages succeeded. Public binaries from the older suite retain historical filenames.
- [ARM64 browser 217,687,137 bytes](https://github.com/sdev-ch/zacte/actions/runs/52318573847): ABI build and x86_64 smoke passed. This is not an ARM64 hardware test.
- [GeckoView media lab](https://github.com/sdev-ch/zacte/actions/runs/52320953750): build and runtime passed. Controlled fixtures only, not proof of general site or receiver compatibility.
- [Browser regression](https://github.com/sdev-ch/zacte/actions/runs/52320943765): build passed, source correlation smoke failed. Do not promote that build.
- [Publication failure](https://github.com/sdev-ch/zacte/actions/runs/52323931150): APK checksum and source checks passed, GitHub release creation returned HTTP 403.

## Required release gates
| Area | Blocking checks |
| --- | --- |
| Source | Reproducible exact commit, pinned dependencies, license and source materials |
| Browser | Launch, navigation, exact correlation, redirect isolation, errors, privacy, appearance, local playback |
| Media | HLS, DASH, progressive MP4/WebM, TS, audio, decoys; distinguish MIME from actual payload |
| Player | Native decode, zapping, audio continuity, multiview, fullscreen, guide, recovery |
| Remote/Connect | Pairing consent, revocation, receiver acknowledgment, network loss, wrong receiver rejection |
| Web | Responsive, multilingual and RTL, links, theme, accessibility, exact public deployed revision |
| Windows | Packaging, installation, portable launch and receiver smoke |
| APK | Single intended ABI, Gecko present, signed package, measured size and checksum |
| Distribution | Real release metadata, exact filenames and bytes, public access, source and SHA verification |
| Physical | ARM64 Android, Android TV, Windows hardware and receiver interoperability; record device and outcome |

A passing build cannot replace runtime proof. Never hide an intermittent failure: preserve logs and reproduce, then require a passing independent campaign. No new version number, no stable certification, and no removed feature without a documented decision. 

## Media-only acceptance (P0)
- Verify exact source from an advancing HTML5 player, including an extensionless address and an unchanged query.
- Verify an actual MSE player fetching a same-frame DASH manifest and segments, then independently decode the detected manifest in Player. Manifest candidates are not proven transferable until the receiver decodes.
- Keep whole-screen casting distinct from media-only casting; verify paired TV/PC receipt with a decoded frame and sustained position advance. Record physical-device results separately from emulator and headless-renderer evidence.
- Run lightweight checks before promoting a prepared branch; batch Android builds and preserve in-flight evidence rather than cancelling for unrelated changes.

## Intrusive advertising regression
Physical report: Psychologies.com, 29 Dec 2026, floating recommendation player and large blank overlay despite 273 aggregate blocks. Check article legibility, scroll, no residual ad slot obstruction and intentional video playback. Use Obfusgated as a separate benchmark; a higher counter is not an acceptance criterion. Test delayed insertion, close controls in explicit ad slots, user toggle and preservation of forms/editorial media. Compare against a maintained open-source filtering engine before declaring comprehensive blocking.

## Form 2.0 development reference — 2026-12-30
[16adeae0](https://github.com/sdev-ch/zacte/commit/16adeae0a4d58255c0e5cee0d10f0baf6ea39fba): [12 CI jobs successful](https://github.com/sdev-ch/zacte/actions/runs/52760510178), [immutable development preview](https://github.com/sdev-ch/zacte/releases/tag/v0.1.5-preview-16adeae0a4d5). Preserve this reference for physical testing. Publication metadata verified; independent download of asset bytes and physical tests not established. Later Connect UI changes require their own CI evidence. All final acceptance gates remain open pending reviewed exact-revision evidence.

## 0.1.5 current evidence
The [engineering ledger](ENGINEERING-0.1.5.md) tracks the current milestone independently of the historical 0.1.4 evidence above. Startup motion, exact final geometry and reduced-motion behavior need visual proof on compiled builds. No new release until the blocking runtime failures and physical acceptance are resolved.

## Visual acceptance — VISUAL-RECIPE-02 candidate
In addition to functional checks, require actual candidate screenshots at five viewport sizes in dark/intermediate/light themes, scoped measured text contrast, no home overflow, visible first media, actual dual/quad decoded frames and in-player native evidence (not launcher after exit). Keep every prior control and source. Review captures before claiming graphical acceptance. Emulator evidence is not physical Android/TV, and scoped contrast checks are not an exhaustive WCAG audit.

## Card layout contract (mandatory)
Use explicit artwork/copy zones and a separate favorite control in normal flow for both list and grid. Every visible title, metadata, progress, thumbnail and favorite rectangle must be nonempty, contained by its own card, and pairwise nonintersecting (1 CSS px rounding tolerance); title separated from art by at least 5 CSS px, controls at least 44 CSS px, no text clipping or page overflow. Fail before lengthy integration tests. Matrix: 320/360/390/412/768/844 landscape/1280/1920 × three themes × list/grid × home/live/radio/movies/favorites/search. Review physical device screenshots; no self-certification from DOM tests alone.

## Continuous protocol security (0.1.5)
See [Security development](SECURITY-DEVELOPMENT.md). Mandatory reusable security workflow for release and Web validation; failed security tests prevent promotion, not parallel build artifacts. Physical and independent security acceptance remain separate.
