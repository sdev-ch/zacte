# Zacte 0.1.5 — One suite

Development preview, not a published release. Baseline 26d3f20dc6e7fb6b2cf0932cb48ead598e5ad35c. Preserve public 0.1.4 downloads and legacy app/protocol identifiers.

- Browser: standalone on phone, TV and PC. GeckoView Android; TV D-pad, leanback, input and fullscreen gates; Windows requires a distinct Gecko/Firefox-source port (not Chromium or relabelled Player).
- Player: phone, TV, Windows and web; TV/IPTV, film, series, documentary, local media and identifiable radio stations with artwork/name. Preserve media decoding tests.
- Remote and Connect: authenticated LAN, scan once, encrypted persistence, rediscovery and explicit revoke. Phone–TV and phone–PC physical acceptance mandatory. No media history in this milestone.
- Retire public Chrome/Brave extensions from 0.1.5 distribution, keep historical code/protocol tests. Internal Gecko extension is not a public extension. Keep native and web player renderers distinct from Browser.
- Improve advertising filtering and runtime rule updates without artificially restricting media formats; preserve security, privacy and user choice. Branded localized error screens, consistent AIO signature, dark/light and TV focus.

Release gates: version consistency, immutable signed or clearly debug-signed build provenance, checksums, automated tests, QR restart and DHCP, authenticated rejection, actual media decoding receipt, radio identity, TV D-pad and physical phone–TV/PC testing. No invented download URLs. Funding presentation distinguishes verified results from work in progress.

Upstream: https://source.firefox.dev/docs/mobile/android/geckoview/index.html and https://source.firefox.dev/docs/setup/windows_build.html

TV Browser first adaptation: same GeckoView Android source, optional touchscreen and camera, Leanback launcher, visible remote focus and camera-less manual pairing fallback. This enables a TV-targeted build but does not establish D-pad navigation inside web content, keyboard usability, full-screen behavior or actual TV device compatibility. Windows Gecko Browser remains an implementation gate. Separate suite workflow builds Remote and Windows Player; public extension builds are not in the new branch workflow.

## Acceptance and product commitments
See [strict acceptance specification](ACCEPTANCE-0.1.5.md) and [machine-readable gates](../quality/acceptance-015.json). Final acceptance must reference one immutable source revision and actual device evidence. Compilation is not acceptance. Never carry a pass from an older commit to a newer one without running the applicable test again.

## TV Browser validation extension
A dedicated Android TV API 36 x86_64 emulator lane now checks the Leanback launcher, deterministic D-pad movement on the native home, opening Settings, returning with Back, and decoded playback with exact source correlation on a controlled fixture. It collects screenshots and logcat, including on failure. It is separate from phone smoke tests and does not certify physical TV, arbitrary in-page navigation, IME or fullscreen behavior. Native home focus is restored when returning home. Release acceptance remains open until physical tests.
