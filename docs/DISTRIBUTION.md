<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Distribution contract

Canonical repository: https://github.com/sdev-ch/zacte
Canonical site: https://sdev-ch.github.io/zacte/
Public downloads: https://github.com/sdev-ch/zacte/releases

A build artifact is not a release. Artifact URLs may expire, require authentication or return 404. A public download must point to an uploaded asset in a non-draft release; a developer artifact may be listed separately only if labeled.

The older suite remains available at v0.1.4-preview.8. Historical filenames are immutable. The earlier universal GeckoView APK is v0.1.4-gecko-physical-f03ac614, 562,025,653 bytes. The validated newer ARM64 build is 217,687,137 bytes, exact source commit 70a48acbe2a147ac696f43114c2f778b014881c5 and CI run 52318573847. Published as [v0.1.4-zacte-browser-arm64-70a48acb](https://github.com/sdev-ch/zacte/releases/tag/v0.1.4-zacte-browser-arm64-70a48acb); [direct APK](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-zacte-browser-arm64-70a48acb/Zacte-0.1.4-GeckoView-Browser-arm64.apk), [checksum](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-zacte-browser-arm64-70a48acb/SHA256SUMS.txt). Publication workflow 52324201914 verified the public checksum. The tag points to the distribution commit, not the compiled source commit; DISTRIBUTION.json and the attached source ZIP preserve exact provenance.

Release process:
1. Verify exact successful build and runtime campaign.
2. Verify asset size, ABI, checksum, source archive revision, and notice materials.
3. Create a distinct draft prerelease; upload assets; make public only when complete.
4. Verify public release metadata and checksum. Do not overwrite immutable old assets.
5. Update primary download links only after publication evidence exists. Keep source and distribution commits explicitly distinguished.
6. Revalidate landing, downloads and README. No CI artifact as the primary consumer download.

Current releases are debug-signed previews. Hardware acceptance and full dependency/distribution review remain separate from successful emulator tests. Never claim universal direct cast or DRM compatibility.


## Compressed Browser preview
The new public ARM64 APK measures 118,345,163 bytes. Source commit `1cebbf60d2545582416b202af1c756f57b6335e1`; build and API 35/36 x86_64 smoke: [52376368400](https://github.com/sdev-ch/zacte/actions/runs/52376368400). Publication and public checksum verified in [52379560834](https://github.com/sdev-ch/zacte/actions/runs/52379560834). [Public APK](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-zacte-browser-arm64-1cebbf60/Zacte-0.1.4-GeckoView-Browser-arm64.apk). Manual direct-link handoff is experimental; receiver decoding and ARM64 physical installation remain unverified. Debug signing keys may differ between CI runners; do not assume upgrade compatibility.


## Plain Z and native UX preview
Public ARM64 APK 118,357,223 bytes. Source commit 581294e944fe5c3200ef684f534c80e684aebeb7; build and API 35/36 emulator smoke [52387317985](https://github.com/sdev-ch/zacte/actions/runs/52387317985). Public checksum and release verified in [52393460504](https://github.com/sdev-ch/zacte/actions/runs/52393460504). [Download](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-zacte-browser-arm64-581294e9/Zacte-0.1.4-GeckoView-Browser-arm64.apk). Physical ARM64, general automatic discovery and hardware receiver acceptance remain open.


## Public HTML media selection preview
Public ARM64 APK: 118,393,223 bytes. Exact source `e17727fe8a24d5aa493a88086a72ac0e65669a3d`. Build and Android API 35/36 smoke: [52487942288](https://github.com/sdev-ch/zacte/actions/runs/52487942288). Publication and checksum: [52497691870](https://github.com/sdev-ch/zacte/actions/runs/52497691870). [APK](https://github.com/sdev-ch/zacte/releases/download/v0.1.4-zacte-browser-arm64-e17727fe/Zacte-0.1.4-GeckoView-Browser-arm64.apk). New public HTML candidate selection passed deterministic Java/JS tests, not yet a native HTTPS fixture. Physical ARM64 and TV/PC acceptance remain open.
