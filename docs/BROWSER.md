# Zapnoria Browser

Android companion for discovering directly accessible media, casting and adding TV/radio library entries.

## Connect
Open Player → Settings → Connected devices. Scan the QR with Browser or paste the full code. The receiver and phone must share a private local network. A verified pairing is saved in Android Keystore storage; forget in Browser or revoke on the receiver. Use matching preview builds.

## Discover and play
Open a normal HTTPS page. Browser checks the selected HTML5 media source, accessible embedded players, public media metadata and eligible observed direct manifests. The candidate list updates while the app is active. A unique selected video can be cast directly; other candidates need manual selection. Confirm on the receiving device. Try the [reference fixture](https://sdev-ch.github.io/zapnoria/test-media.html) first.

Not all players expose a transferable source: DRM, blob/media-source players, private sessions, cross-origin frames and provider restrictions may prevent playback. No reconstruction of protected streams, cookies or license interception. A detected URL is not proof of playability.

## Library
Choose Add TV or Add radio. Confirm on the receiver. Locked settings require the PIN. Temporary query URLs are rejected for permanent storage.

## Security
System WebView with HTTPS, file/content access disabled, no native JavaScript bridge, third-party cookies disabled and website permissions denied. No automatic media transmission. Keep the WebView updated. Pairing codes are secrets.

[User guide](https://sdev-ch.github.io/zapnoria/docs/) · [Architecture](ARCHITECTURE.md) · [Development](DEVELOPMENT.md) · [Physical acceptance](DEVELOPMENT.md#physical-acceptance)
