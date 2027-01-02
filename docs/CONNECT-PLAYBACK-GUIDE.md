# Zacte Connect — Playback synchronization
Copyright © 2027 AIO · AGPL-3.0-only for new original work.
Protocol implementation reference: [CONNECT-CHECKPOINTS.md](CONNECT-CHECKPOINTS.md).

## User workflow (0.1.5 development)
1. Enable movie resume in the private Player library. Open Connect → Synchronize playback. Unlock or create a local vault with a strong unique passphrase.
2. On both screens compare the full public identity fingerprints using a trusted channel, then associate the other screen. Never copy the vault passphrase or private key.
3. Select the same film or episode on each screen. Create an invitation: Zacte generates a random pairwise media key when needed and includes it in the invitation. Copy that one invitation to the other screen and accept it for the selected matching media, then return the response. Each pair uses a distinct key. The receiver checks both pinned device identities and the key commitment before accepting. Existing remembered keys cannot be silently replaced. Establish the first authenticated connection to complete the association. Repeat for other trusted screens.
4. Select a movie with a saved position, then Share my position with associated screens. All previously bound screens receive a pending record in the local encrypted vault. A connected selected screen can receive it immediately; an offline screen receives it on the next explicit authenticated connection. Disconnect and choose another screen without reopening the vault.
5. Exchange invitation and response on each connection. A confirmed receipt means that screen committed the record; it does not mean it opened the film. On the receiving screen choose Use position in my library, then open the film. No automatic playback.
6. Forget screen to revoke trust and retire its keys locally. Remote copies are not remotely erased. Keep passphrases and backups private.

## Data and state
Each device has its own P-256 identity and AES-GCM sealed IndexedDB vault. A media binding is per peer and maps a local-only digest of media identity/source to a random 128-bit wire key. A multi-screen publication is an atomic local transaction that writes a separate direct-origin checkpoint per bound peer and marks each key pending. No global media identifier or foreign-origin forwarding. The wire includes bounded position/duration, opaque writer/key, logical sequence, authenticated scope and receipt. No media URL, title or account sent.
An authenticated correlated receipt clears a pending record only if its version still matches; newer queued records survive old receipts. A winning remote record supersedes the pending local record. Revocation and forget remove pending records and retire keys. Counter advances are bounded; ties favor clears and then writer identity, not device clocks. This is pairwise conflict resolution, not a globally ordered group register.

## Security and failure behavior
Wrong fingerprints, scope mismatch, unknown/retired keys, forged writer identities, oversized frames, stale vault handles and unconfirmed receipts fail closed. Queue is bounded by existing peer/key limits; receipt timeout closes the session without claiming delivery. No automatic retry loop, no server relay, no external SDK. Storage uses WebCrypto; unlocked devices and compromised origin are outside the protection boundary. Restoring an old whole vault can roll back trust. Manual exchange must occur on a trusted channel; this is not an independent cryptographic audit.
The current implementation uses explicit sessions; it does not yet automatically discover/reconnect in the background, converge concurrent writes across an entire mesh, synchronize live media or podcasts, or provide physical TV/phone acceptance. Native distribution remains a separate gate.

## Reproducible acceptance
- `node --test tests/connect-checkpoint-register.test.cjs tests/connect-vault.test.cjs`
- `python tests/connect_store_runtime.py`
- `python tests/connect_durable_transport.py`
- `python tests/connect_playback_sync_ui.py`
- `python tests/connect_multiscreen_runtime.py`
Install Playwright Chromium and Firefox per the Web CI workflow. Tests use synthetic media identities and real WebRTC/IndexedDB, including three browser contexts, offline restart, separate receipts and explicit import. They do not establish actual playback seek on physical devices. See exact revision workflow evidence before promotion.

The automatic delivery method explicitly reads only a staged checkpoint inside the serialized transport operation. Ordinary saved positions require the explicit Send or Retry control; an empty queue sends nothing. The transport test verifies that a normal local checkpoint is not automatically resent.

### Invitation envelope
The UI wrapper `zacte-playback-invitation` v1 carries the random pairwise media key and the existing signed-transcript WebRTC offer, not a private signing key or media URL. Treat the wrapper as private and transfer only to the intended screen; it is not encrypted signaling. The key is an opaque media identifier, not the authentication secret. The receiver requires the already pinned peer and matching local media selection, validates the key commitment and expected offer identities before binding, and still requires mutual session proof. Existing raw offers are accepted only with an explicitly supplied matching key. Clipboard copy is explicit, with selection fallback. No automatic pinning or trust-on-first-use. A local binding may be persisted before proof succeeds; the user can revoke the association if the exchange fails. The separate media-handoff protocol is unchanged.

### Podcast continuity (Web/desktop development)
Stable personal HTTPS podcast episodes can be selected in the same sync dialog once a finite duration has been measured. Existing position-only entries remain readable but are not exported without a measured duration. Imported checkpoints use the duration guard on Web playback and clear if the episode length changes beyond the existing tolerance. No provider credentials or episode URL are shared. Native podcast callback currently does not supply duration; native podcast sync is not enabled in this revision. Player adapter regression verifies selection, export, import, reload and rejection of legacy position-only export. Real cross-device podcast playback/seek and native duration support remain to be tested. CI pending.

### Screen names and offline resume
Give a trusted screen a recognizable local name. Names are stored in the encrypted vault, never transmitted, and removed when that peer is revoked. A previously committed position can be explicitly imported while the other device is offline: unlock, select the associated screen and media, then use the saved position. The association and exact record are re-read from the current vault before import; stale or revoked handles fail closed. No implicit playback or remote delivery claim. Tests verify name persistence and offline import on Chromium and Firefox. CI pending.

### Native Remote address recovery candidate
When a saved receiver cannot be reached, foreground Remote can perform one bounded DNS-SD discovery and authenticate at up to eight distinct private IPv4 hints. Only a successful PING under the already saved pairing secret updates the address; no untrusted auto-pairing and no replay of the failed control command. A cancelled/paused operation cannot install a new address. This is native receiver recovery, not automatic WebRTC signaling. Unit and integration CI pending.

### Encrypted library recovery v2
Existing AES-GCM recovery files now include the allowlisted Player appearance and behavior preferences in addition to the library, favorites, recent channels, hidden entries, feeds and private subscription credentials. On restore, public library entries can persist normally; private sources and credential-bearing links are never reclassified as public by a missing private flag. Old backups remain conservative. A failed library persistence returns to the previous in-memory library. Private credentials may still require unlocking the encrypted backup after restart. No device private identity or pairing secret is copied. Distributed replication, native transfer history and full cross-product settings recovery remain separate work. CI pending.
