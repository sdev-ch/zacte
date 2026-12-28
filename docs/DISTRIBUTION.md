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
