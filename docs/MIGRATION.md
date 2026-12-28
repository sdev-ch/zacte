# Migration ledger — 0.1.4

Public name: Zacte. Technical continuity: the previous Zapnoria repository and existing application IDs, profile path, local storage keys, pairing protocol, package namespaces and immutable public release assets remain intentionally compatible.

## Review surfaces
- GitHub README/header, About metadata, public URLs, documentation and changelog.
- Landing, light/dark themes, player, demo, screenshots, download inventory.
- Android Player and Remote, GeckoView Browser, Windows shell, Chrome Cast.
- Source and release provenance, dependency permissions, signing and update compatibility.
- Native device and web accessibility, language and RTL, physical test results.

## Evidence and open work
The new visual identity, live Web demo and generated screenshots are tested on Chromium. The Android/TV and Windows application packaging must be independently validated before new public binaries replace legacy downloads. GeckoView is the target Browser; it is still a preview, and direct receiver handoff remains unfinished.

The GitHub repository description is separate metadata. Update it via repository settings when administrator tooling is available. Main branch protection and private security settings must be verified by the owner, not inferred from the CI configuration. Preserve historic releases as-is. Do not erase legacy internal keys before a data migration and rollback test.

New branded binaries require [quality gates](QUALITY-GATES.md), [security review](../SECURITY.md) and [distribution checks](DISTRIBUTION.md).
