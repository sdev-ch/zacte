# Form 2.0 runtime integration — staged audit

Baseline: d86464d9c020971ccfa6a0485d7b760ca1207e82, 30 Dec 2026. Release branch and published preview unchanged by this staging branch. No build or runtime claim.

## Findings and staged changes
- Baseline: 258 base IDs, 258 compact variants, 4 filled compatibility symbols. 45 shared native cases; exact path geometry and stroke agreement found. Player native has five active legacy/fallback command kinds: exit, retry, last, categories, channels. Bind them to back, refresh, skip-previous, grid, channel-list, retaining fallback code.
- Browser: link, lock and smartphone were requested by menu rows but had no corresponding canonical or fallback drawing, resulting in empty paths. Map them and use distinct existing new/close tab, QR scan, screen mirroring, copy, language, diagnostics, DNS and favorite removal glyphs. The actions, labels and security guards are unchanged. No new capability is implied.
- Remote: volume rocker used channel plus/minus IDs and last/mute/live used local fallbacks. Bind canonical volume plus/minus, skip-previous, mute, return-live; preserve existing commands and labels.
- Web: four old keys lack canonical IDs: sport, news, retry, palette. Sport/news are real category artwork and must not be silently removed or replaced with unrelated artwork. Retry/palette are retained compatibility keys. Separate radio from music, local-media from open-player, sound from radio, layout from multiview, vault lock/save/unlock from unrelated symbols. No additional catalogue IDs without approved semantics.
- Staged source audit: 62 shared native glyph cases, exact path match verified. Added an automated source parity check; CI, rasterization, optical and physical tests not run on this branch.

## Queue
Eight release-preview runs queued at audit; the latest run's six initial jobs have no assigned runner. Trigger concurrency is per SHA, so repeated release pushes create independent builds. Root cause of unassigned runners unknown; check account Actions usage/billing/runner capacity and GitHub service status separately. Do not cancel or weaken tests automatically. This staging branch is outside configured release push triggers; no PR opened. Consolidate tested changes onto release only after reviewing the queued exact-revision results.

## Remaining acceptance
Measure at 16/18/24/36 px in each theme, check contrast, focus, clipping, RTL, D-pad and accessibility, capture matching baseline/proposal screens. Exercise all existing menu commands and actual media playback. Keep all acceptance gates open. Windows Gecko Browser and native/Web Connect interoperability remain separate engineering blockers.
