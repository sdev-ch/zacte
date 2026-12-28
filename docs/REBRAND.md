<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Zacte transition — 0.1.4

Formerly Zapnoria. Accepted identity: **Zacte**, **Zap And Control Time & Entertainment**. Product family: Zacte Browser, Zacte Player, Zacte Remote, Zacte Connect. AIO unchanged. No version bump.

- Preserve all Git history, branches, tags, releases and test evidence.
- Baseline: `f03ac6146a831df21d823f906c51ff0223963e8e`. [Physical preview workflow](https://github.com/sdev-ch/zapnoria/actions/runs/52296354811) passed build, Android smoke and publish.
- Rebrand the active GeckoView browser and project documentation first. No WebView as target.
- Keep established Android application IDs, namespaces, extension IDs, LAN discovery identifiers, pairing formats, persistence keys and previous download URLs until separately tested migration.
- Existing Player, Remote, Windows, web site and published releases retain legacy branding until their own migration and regression tests.
- Rename the existing repository to `zacte` via GitHub Settings when available. Update GitHub Pages URLs, publishing scripts, badges and external links after actual rename. Never invent download links.
- New original contributions GPL-3.0-or-later; preserve inherited Apache and third-party rights. See [license scope](../LICENSES/README.md). New public binary distribution requires dependency/license and corresponding-source review plus successful tests.

Real ARM64 device playback and direct receiver handoff remain acceptance gates. The previous public APK is an unchanged legacy preview, not a Zacte-branded binary.
