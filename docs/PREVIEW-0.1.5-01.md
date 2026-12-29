# Zacte 0.1.5 — first development preview

**THE END OF ENDLESS. / THE RIGHT TO ZAP.**

Internal evaluation snapshot, not a public release or a signed production candidate. Public releases remain 0.1.4. All listed workflow runs finished successfully, and all listed archives were present and unexpired when checked. GitHub sign-in and artifact access required; archives may expire. No binary has been re-signed or repackaged. The browser and Android Player artifacts were built at earlier revisions; comparison with the snapshot shows no subsequent changes to their respective source trees. This does not replace an all-components build from one immutable commit.

## Download and provenance

| Component | Archive | Build commit | Installer / entry |
|---|---|---|---|
| Browser Android ARM64 | [ZIP](https://github.com/sdev-ch/zacte/actions/runs/52627603495/artifacts/18189856534) | [e401678d](https://github.com/sdev-ch/zacte/commit/e401678dc27f0849e8979656b30d8bb3422723fd) | `Zacte-0.1.5-GeckoView-Browser-arm64.apk` |
| Player Android mobile / TV | [ZIP](https://github.com/sdev-ch/zacte/actions/runs/52622593782/artifacts/18187637993) | [44ad82f7](https://github.com/sdev-ch/zacte/commit/44ad82f74390db02e3d0e28af146b827033322d3) | `Zacte-0.1.5-Player-Android-TV.apk` |
| Player Windows x64 | [ZIP](https://github.com/sdev-ch/zacte/actions/runs/52633681738/artifacts/18191934728) | [b610414e](https://github.com/sdev-ch/zacte/commit/b610414ef1f6d149c37f338cf420a937275cd8f6) | `Zacte-0.1.5-Windows-x64-Setup.exe / Portable.exe` |
| Remote Android | [ZIP](https://github.com/sdev-ch/zacte/actions/runs/52633681738/artifacts/18190724391) | [b610414e](https://github.com/sdev-ch/zacte/commit/b610414ef1f6d149c37f338cf420a937275cd8f6) | `Zacte-0.1.5-Remote-Android.apk` |
| Landing and Player Web | [ZIP](https://github.com/sdev-ch/zacte/actions/runs/52633681738/artifacts/18190988582) | [b610414e](https://github.com/sdev-ch/zacte/commit/b610414ef1f6d149c37f338cf420a937275cd8f6) | `index.html / player.html` |

Archive-level SHA-256 digests from Actions metadata (not individual APK/EXE hashes):
- Browser Android ARM64: `6c89e12ff9292a684db9b809e60219e98ed9a6d96101f40387e9237675f855cb`
- Player Android mobile / TV: `98d29408d0f4798977a86ee5867bf6323aa65693ee7b8f316deb06152b3ba565`
- Player Windows x64: `9d3b75c86fd0d0c1e6b8b8ed54ccfb8fbcf3b3ece1c8462ca0b8dd6e403361c2`
- Remote Android: `7c3029e603f3694aa5b52213d62d6b3efa9952734530edd5f2ecd0a9953c38ce`
- Landing and Player Web: `668692c166eb5a7e8eef348a611107e1248d9c3dfeee12892ef48da8f5d7c7e3`
Each application archive includes its own SHA256SUMS.txt according to the build workflow. Windows also includes WINDOWS-SIGNATURES.txt. Android builds are debug signed, not production signed. Back up existing configuration first; debug-key mismatch may require uninstalling the previous version and can erase local data. Do not bypass operating-system warnings for untrusted software.

## Quick start
- Unzip each selected archive into a separate folder. On Android use the appropriate APK for your device; Browser ARM64 needs a compatible ARM64 Android device. On Windows use the setup or portable executable after verifying hash and signature status.
- For the website, extract the whole ZIP, keep the relative asset paths intact, run `python -m http.server 8080 --bind 127.0.0.1` in the directory containing index.html, then visit http://127.0.0.1:8080/. Player Web is /player.html. The local HTTP preview does not establish production HTTPS/CORS compatibility.
- On the same private LAN, open Player connection settings, display the pairing QR, pair Browser or Remote, then send a compatible media source. Do not expose Connect ports to the Internet.

## Physical acceptance checklist (not yet passed)
1. Browser: open a chosen media page, play in independent Player, close via Back and close button. Original tab should remain or recover; no duplicate audio. Test low-memory phone, mobile swipe menu dismissal and TV focus.
2. Player: import authorized M3U and XMLTV, switch television/radio/local media, inspect station identity, pause and stop, verify single selected audio in MultiView. Test touch and remote navigation.
3. Connect: phone to TV and Windows, actual decoded playback, pair persistence, rename/forget, interruption and LAN address change. Verify refusal of revoked credentials.
4. Web: responsive 390/768/1440 widths, French and English, dark/light, reduced motion and verified downloads; no imposed endless animation or engagement trap.
5. Record exact build revision, device/OS, source category (not credentials or private URLs), expected/observed result, screenshot and reproducible steps.

## Boundaries
Windows Gecko Browser remains unimplemented. Direct NAS discovery, dedicated cloud connectors and advanced focused reading remain future scope. No universal playback, DRM or ad-removal guarantee. The new landing is a staged site artifact, not yet a production deployment. Physical acceptance and security review remain open. See [acceptance gates](ACCEPTANCE-0.1.5.md), [product vision](PRODUCT-VISION.md), and [manifesto](MANIFESTO.md).
