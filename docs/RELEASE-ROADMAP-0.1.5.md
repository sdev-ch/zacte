# Zacte 0.1.5 — release closure
Scope frozen. Owner-selected flat Z, Mineral Jade, dark/light/mist, no other themes. Attention autonomy and privacy; no anti-platform rhetoric. Distinguish public development preview from complete suite and stable acceptance.
## Audit baseline
Run 52700993206: Android Player builds, Mobile runtime, Windows Player build, Remote, Browser mobile 35/36 and TV runtime, Web, receiver succeeded; Player TV runtime cancelled, publish skipped. Run 52702445932 cancelled. No public unified 0.1.5 was verified. Current corrections require a new run.
## Work in order
1. Keep one active complete preview workflow at a time. Fix failed or cancelled TV runtime without weakening tests. Check package IDs, ABI, signature, hashes.
2. Player Mobile, TV, Desktop, Web; Remote Android; integrated Connect: regression test all at same SHA. No combined mobile/TV binary.
3. Browser Mobile and TV: fixed edition builds, independent package/launcher, touch versus D-pad, TV ARM64 and x86_64. Validate error recovery, viewport, keyboard, tabs, consent and local handoff. APKs only advertised on verified release.
4. Browser Desktop Windows is still absent. Use Mozilla Firefox desktop Gecko source, not Android GeckoView, Electron or Chromium. First establish pinned upstream source and reproducible Windows build with legitimate unbranded/custom branding; then integrate media detection, local authenticated Connect, privacy controls, three themes, error UX, resize/zoom and keyboard, sign/verify installer. Reference https://source.firefox.dev/docs/setup/windows_build.html . No claim of implemented port. This remains a blocker for a complete suite.
5. Landing: official SVGs, real same-revision captures (browser test evidence and web acceptance), explicit illustration labels, attention research with limits, privacy, separate edition cards, three themes. No third-party autoplay. Validate responsive layouts, keyboard, reduced motion and FR/EN; verify all download destinations and hashes. Do not label a partial preview as complete.
6. Publish test preview only after required jobs pass. Production Pages deployment is separate, must verify HTTP, asset links, build.json and actual screenshots. Physical acceptance/security review still required before stable release. 
## Done criteria
All eight distribution components (Player 4 editions, Browser 3 editions, Remote) and integrated Connect work, links resolve, real build provenance, same revision and documented evidence. No claim that test preview equals production. No 0.2.0 change.
