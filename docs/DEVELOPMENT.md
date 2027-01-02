# Development and release

## Repository map

- `web/`: shared library, UI, browser playback and locales.
- `android/app/`: native Android and TV playback.
- `android/browser/`, `android/remote/`, `android/remote-common/`: companion apps and protocol.
- `desktop/`: Windows packaging and receiver.
- `extension/`: Chrome MV3 extension.
- `site/`: landing, user documentation and reference media page.
- `tests/`, `scripts/`, `.github/workflows/`: automated validation and builds.

## Verification

Run the package scripts in [package.json](../package.json), desktop Node tests and the Gradle tasks defined in [build.yml](../.github/workflows/build.yml). The pipeline builds APKs and Windows packages, runs Android emulator groups, captures Web profiles, checks the exact deployed revision and publishes a complete preview. A green run does not certify physical devices or external providers. No failed tests may be treated as passes.

## Physical acceptance

Test distinct visual channels and rapid zapping; old frames must not flash. Pair Android Browser, Remote and Chrome independently; revoke and reconnect. Cast the public reference fixture, then representative authorized real-world streams. Test 2/4-view, playback and audio, orientation, D-pad, PIN, persistent library, low-memory playback and modal readability. Record actual hardware and OS version. The previous preview remains available if the new candidate fails.

## Release

Preview tags are immutable. Increment Android versionCode for updates, preserve application identifiers, publish checksums and signing report. Production requires signing and distribution approval. [Actions](https://github.com/sdev-ch/zapnoria/actions) · [Releases](https://github.com/sdev-ch/zapnoria/releases).

## Isolated Windows packaging
`npm run build:windows --prefix desktop` stages the same Player, then builds in a disposable directory outside the repository. It refuses local package links and retains the exact generated npm lockfile and manifest with runtime notices. NSIS produces Setup and Portable EXE without paid installer tooling. The Windows host and optional code-signing certificate are separate from the open-source application. Development artifacts remain separate from approved public distribution.
