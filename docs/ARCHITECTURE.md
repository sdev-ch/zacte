# Zacte — architecture and security

[Product charter](PROJECT.md) · [Quality gates](QUALITY-GATES.md) · [Distribution](DISTRIBUTION.md)

The system spans Player, Browser, Remote, Zacte Connect and Signal. The official media handoff and remote control use the project's authenticated local protocol, without the Google Cast SDK. The inherited WebView implementation and browser extension remain engineering references; the active Browser and native receiver are built and tested on release/0.1.5. Physical device acceptance remains separate.

## Components

| Layer | Implementation | Responsibility |
|---|---|---|
| Player Android | Java, AndroidX, Media3/ExoPlayer | Native decoding, surfaces, audio selection, optional Signal |
| Player Web | HTML, CSS, JS, HLS.js, Web Crypto | UI, config, browser playback |
| Windows | Electron, Node.js, NSIS | Packaged Web player, network transport and local receiver |
| Browser (target) | GeckoView, Java, built-in WebExtension | HTTPS navigation, frame-scoped network evidence and exact playback-source correlation; candidate/receiver integration pending |
| Browser (legacy reference) | Android System WebView, Java | Existing discovery and handoff regression baseline, not the new consumer engine |
| Remote | AndroidX, ZXing | Pairing, catalog, authenticated commands |
| Connect | Authenticated LAN transport, WebRTC experimental checkpoint transport | Discovery, association, media handoff and control of compatible Zacte receivers; durable checkpoint integration is pending |

## Local connection

Receiver starts on a private IPv4 address. TCP 38741 carries challenge-bound HMAC commands; HTTP 38742 provides challenge, authenticated pairing and Cast for the extension. AES-GCM protects link payloads. HTTP metadata is visible on the LAN; this is not TLS. No ports should be exposed to the Internet. QR/text carries a secret; sharing it grants access. Android credentials use Keystore and no-backup storage. Chrome session storage is local to the extension and clears on browser shutdown. Revoke at receiver to disable the session.

Browser never exposes native controls to untrusted pages. No cookies, authorization headers or license interception. Only directly accessible media candidates are offered. Embedded frames are limited to accessible same-origin documents; observed manifests are unverified candidates. Protected and blob players are not reconstructed. Source compatibility is not guaranteed.

## Playback

Original decoding is default. Optional Signal effects are guarded by device resources and fallback. Zapping clears the previous item and shutter before new preparation. MultiView depends on available decoders and bandwidth. Native and browser implementations share data conventions, not identical decoding engines.

## References

[Android Media3](https://developer.android.com/media/media3) · [WebView security](https://developer.android.com/privacy-and-security/security-tips) · [Chrome extensions](https://developer.chrome.com/docs/extensions) · [HLS.js](https://github.com/video-dev/hls.js) · [Electron](https://www.electronjs.org/docs/latest/) · [ZXing](https://github.com/zxing/zxing)
