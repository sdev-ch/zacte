# Preview 4 — test guide

Version 0.1.4; candidate tag v0.1.4-preview.4. Install matching packages from [Releases](https://github.com/sdev-ch/zapnoria/releases).

## Chrome → TV or PC

1. Start Player and open Settings → Connected devices → Connect.
2. In Chrome Cast, type the five-character screen locator. This encodes a private IPv4 address; it is not a secret or discovery scan. The extension requests access to that single host. On the setup page press Connect.
3. Compare the six-digit verification number displayed on Chrome and Player. Approve on Player only if identical. The short-code window expires after 90 seconds; individual handshakes are limited to 60 seconds and three attempts per open window. Reopen the dialog to retry.
4. Return to the media tab, open Cast, select a compatible authorized direct link and send. Confirm playback on the receiver.

QR and full pairing code remain fallback options. Browser and Remote retain QR. The new protocol uses ephemeral P-256 ECDH, commitment before public-key reveal, a user-verified short authentication string and AES-GCM for the existing shared receiver secret. This is a new project-specific protocol, not independently security-audited. Do not expose LAN ports to the internet; revoke pairing if a device is lost.

## Browser emulator acceptance

- Previous tests: media links, rejected credential URLs, exact source priority, ambiguous players.
- New test: CI generates moving H.264/AAC MP4, packages it in the instrumentation APK only, and serves it to the actual Android WebView through deterministic HTTPS fixture interception. A same-origin iframe appears after 1.8 seconds. The test requires decoded video dimensions, advancing playback time and the exact selected URL in the native Cast action. The test-only automatic playback setting is not enabled in production.
- These tests do not prove compatibility with cross-origin, DRM, session-protected or browser-only streams. They do not test FilmoFlix or claim that all streaming websites work.
- Physical manual test: open https://sdev-ch.github.io/zapnoria/test-media.html in Browser, pair using QR, choose the original demo video, send and confirm on Android TV or Windows. Try a public authorized HLS source separately. Capture actual startup, audio and network behavior.

## Other physical checks

Previous-frame flash during 30 channel switches; Remote/Browser reconnection; Chrome extension reloaded from matching ZIP; four-stream hardware capacity; settings and About accessibility with D-pad; portrait and landscape; no regressions in library persistence. A green CI run is not physical-device certification.
