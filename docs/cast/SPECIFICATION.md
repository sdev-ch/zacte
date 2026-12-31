# Zacte Cast — engineering specification, draft 0.1
2026-12-31. Proposed architecture, not a released wire protocol. Product remains 0.1.5. Independent AIO design; FCast is a comparison target, not a dependency or code source. Use proven open standards and libraries, not invented cryptography.

## Architecture
Connect establishes trusted peer relationships; Cast transfers authorized media intent; Browser observes and classifies eligible media; Player decodes and renders; Remote controls within granted permissions; Signal measures actual quality; Cast Library manages saved user-selected resources. Any capable peer can initiate or receive. No mandatory account, central relay or signaling, added advertising or attention tracking for local Zacte use. The media origin may require Internet access.
1. Network: local IPv4/IPv6 target; Wi-Fi/Ethernet; DNS-SD untrusted discovery hints; IP changes do not redefine identity; respect isolation and platform permissions.
2. Transport: proposed TLS 1.3 native adapter with mutually authenticated peer identities; WebRTC reliable ordered DataChannel over DTLS/SCTP/ICE host candidates. Browser cannot open arbitrary TCP. Native WebRTC adapter required for interoperability. No external STUN/TURN by default or insecure downgrade. QUIC is a research alternative only if measured benefit.
3. Session: scoped per-peer permissions, authenticated version and capability negotiation, bounded messages, replay protection, revocation and reconnect. QR bootstrap needs reviewed transcript-bound identity confirmation; never put permanent secrets in QR. No custom crypto. OS keystore where supported; browser persistence limitations explicit.
4. Control/media separation: receiver fetches eligible user-authorized source directly where supported; exact URI/query preserved for explicitly approved temporary playback. No hidden source extraction, cookie or DRM bypass. File transfer and screen mirroring are separate opt-in profiles. Google Cast is separate compatibility adapter.
5. User experience: choose screen, send or add to list, confirm when required, truthful playback status. No IP/SDP/codec configuration in ordinary use. Receiver can always decline, pause or stop. No forced next item. See CAST-LIBRARY.md and MEDIA-QUALITY.md.

## Current baseline and migration
Native ZAP-REMOTE-1 uses private IPv4 TCP, DNS-SD, nonce/HMAC-SHA256, AES-GCM for sensitive payloads, receiver-wide key and tracked receipts. Web experimental host-only RTCDataChannel manual offer/answer and mutual confirmation, temporary session. Native/Web universal interoperability and per-peer keys not validated. Preserve existing paths and preview. Draft does not change wire identifiers, production transport, security settings or product version.

## Candidate application contract
Provisional ZCP envelope: bounded UTF-8 JSON object v/type/session/seq/id/body. Maximum 16384 bytes, native 4-byte unsigned big-endian length prefix, RTC one text frame. Reject malformed UTF-8, duplicate keys, unexpected fields, unsupported types, over-limit messages before allocation. Session/request identifiers random 128-bit hex; sequence strictly increasing by one per direction/session. Authenticated session bound to identities, permissions and negotiated version; no app commands before authorization. Bootstrap specification and cross-language vectors remain open. No compression or early-data side effects.
Message families: capabilities, cast.offer, cast.decision, cast.receipt, cast.status, playback.command, collection.propose, collection.decision, collection.snapshot, collection.patch, session.close. Collection operations and playback consent separate. Receiver owns collection state; optimistic revision conflict detection, idempotent request IDs, bounded replay records, never silently replay uncertain offer.
Lifecycle: offer -> received -> accepted/declined -> loading -> first-frame or first-audio -> playing -> paused/buffering -> playing -> ended/stopped. Failed, cancelled and local timeout distinct; timeout means unknown remote state. Receipts bound to receiver/media generation/request ID and monotonic revision. Consent is not decoding; first-frame/audio and sustained progress require receiver evidence. If output cannot be observed, label decoder/clock evidence only. One controller lease by default; receiver can revoke. Reconcile on reconnect. Never silently autoplay next resource.

## Security and release
Threats: malicious LAN/discovery, MITM, replay, stolen pairing material, compromised trusted device, hostile URLs/redirects and exhaustion. Per-peer scoped grants, user confirmation for persistent collection writes, expiry/revocation, rate and memory bounds, no secrets/signed URI in logs/history. No automatic re-fetch of expired credentials. No TLS interception or network permission bypass. Security review and independent endpoints before deployment. Existing acceptance gates remain open; no claim of superiority without reproducible evidence.
References: https://www.rfc-editor.org/rfc/rfc8446 ; https://www.rfc-editor.org/rfc/rfc8831 ; https://www.rfc-editor.org/rfc/rfc8445 ; https://www.rfc-editor.org/rfc/rfc6763 ; https://www.rfc-editor.org/rfc/rfc8259 . Existing ../CONNECT-WEB-0.1.5.md and ../BROWSER-RECEIVER-PROOF.md .

## Private registry extension (draft)
See [private replicated library](PRIVATE-REPLICATION.md) and [intelligent Remote/Player UX](REMOTE-AND-PLAYER-UX.md). Membership is distinct from playback pairing; use bounded authenticated delta/snapshot transport and explicit sync grants. No blockchain, central relay, or public catalogue required. Local-only compatibility remains unchanged.

## Personal universe onboarding (draft)
[Configure once](UNIVERSE-ONBOARDING.md) defines scoped configuration replication, per-device overrides, safe enrollment and recovery. Explicit allowlist only; no credential/profile cloning or implicit membership grants. No production protocol change.

## Private recovery and security audit
See [private recovery](PRIVATE-RECOVERY.md), [security audit](SECURITY-AND-RECOVERY-AUDIT.md) and RECOVERY-GATES.json. Optional user-owned encrypted backup complements local replication; no mandatory cloud. Existing manual vault preserved. New gates open; no automatic recovery implementation yet.

## Versioned synchronization contract
[Private universe synchronization](SYNC-PROTOCOL.md) specifies negotiation, causal identities, TV approval, staging, durable commit, receipt binding, retry and recovery. Draft only, no production wire change.
