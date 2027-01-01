# Connect checkpoint register — experimental engineering candidate

Status: transport-independent prototype; **not wired to Connect, not a released feature**.
Keep the existing Connect v1 wire protocol unchanged until a capability-negotiated extension and authenticated transport are reviewed. No changes to Player UI or native release artifacts.

## Scope and privacy

- Explicitly opt in to sharing selected finite films or episodes. Local-only is the default. Never include demo, live, temporary, private or authenticated source checkpoints in this initial scope.
- The shared media key is a random 128-bit opaque identifier provisioned by explicit matching of the same media on both devices. Do not derive it from URLs (even hashed URLs), names or account IDs. Pairing, matching, encrypted storage and key lifecycle are not implemented by this module.
- Each message contains only version, shared media key, authenticated writer ID, bounded logical sequence, position or cleared state, and finite duration. No URL, title, timestamp, credentials, playback history or device location. The register still represents viewing activity; user consent, authorization and encrypted transport are required.
- The receiver must supply the authenticated direct peer ID and an explicit set of permitted media keys. The register rejects another writer's message and unknown keys. No relay or multi-hop trust. Existing Web transport is experimental and uses mutual code confirmation; durable authenticated native/Web pairing, capabilities, revocation and replay-safe session integration remain prerequisites.

## Conflict and deletion semantics

One register per authorized shared key. A new deliberate local checkpoint increments the largest accepted sequence for that register; receiving an event does not create a new event. A higher sequence wins; equal sequence clears beat positions, then the opaque writer ID breaks remaining ties. Same writer and sequence with divergent payload is rejected. This gives deterministic convergence for peers that receive the same valid records; it does not guarantee delivery or multi-device convergence by itself. Offline conflicts must remain explainable to users: a later logical event may be a smaller playback position. No use of device wall clocks or maximum watched time.

A clear/finished event is a tombstone, not physical deletion of sync state. Keep it until all relevant peers have acknowledged it or the sharing relationship is explicitly reset with fresh keys; otherwise a delayed checkpoint can resurrect it. Durable deletion, bounded storage and acknowledgement management are not implemented. The module never auto-plays or automatically seeks an active device; resume remains an intentional user action, only on a finite matching duration. Maximum sequence exhaustion fails closed; never wrap, reset or accept an unbounded remote jump without a reviewed policy.

## Integration acceptance (open)

1. Encrypted persistent peer identity, mutual authorization and explicit per-media matching; invalid/revoked peer negative tests.
2. Capability/version negotiation, bounded authenticated frames, replay and counter advance policy, atomic persistence and crash recovery.
3. Two devices with same authorized film, actual seek and decode after restart; stale, duplicate, reordered, concurrent and offline events.
4. Clear/finish and forget-peer propagation, tombstone acknowledgements and no stale reappearance; opt-out purges shared state.
5. Third device, physical Android TV/Mobile/PC and Web interoperability; no private source or credential leakage; no unsolicited autoplay.
6. Keep existing 288-case graphical acceptance and all media/transport tests. No protocol or security claim before exact integration evidence.

The prototype unit tests use synthetic IDs/positions only. No real media or network.

## Experimental WebRTC session extension

This candidate now connects the register to the existing WebRTC Peer only when both sides explicitly supply an authorized opaque media-key list. New invitation capability includes an ephemeral writer ID; both capabilities and IDs enter the mutual-verification transcript. Legacy clients use the unchanged transcript and do not send checkpoints. A single-sided opt-in is not consent. No UI, durable identity, key distribution or persistence is introduced. Keys are provisioned by the test harness only. Session state is capped at 32 keys, 256 events and a maximum forward sequence jump of 64; invalid frames close the connection. The existing 8 KiB frame limit remains. No automatic seek or playback. State is erased on close. This is not a durable sync protocol; direct two-peer session tests cannot establish cross-device, offline or multi-device security. Existing real Chromium/Firefox transfer and UI tests remain, plus negotiated bidirectional checkpoints, clear, stale event, excessive counter and legacy fallback. The dedicated candidate workflow is non-publishing.

## Sealed local association state — candidate

Added an independent WebCrypto vault (P-256 device signing identity; full SHA-256 public-key fingerprint; PBKDF2-SHA256 310,000 iterations; AES-256-GCM with fresh random 96-bit IV and 128-bit salt per seal). This module does not access localStorage, the network, or the Player. An explicit caller must compare the full fingerprint over a verified channel before pinning. The passphrase must be supplied by the user; minimum length is not a strength guarantee. Private key is exportable in the unlocked process and must never be logged or stored in plaintext. It cannot protect against a compromised origin, malicious script or unlocked device.

The encrypted state contains at most 16 direct peers and 32 keys per peer, records including clear tombstones, and no URL/title/credentials. Each key belongs to one peer relationship in this prototype. Mutations return validated new state; callers must serialize updates and atomically replace the sealed blob. Reusing a previously forgotten key is unsafe; a future key lifecycle must guarantee fresh keys for new authorizations. Revocation removes local trust and shared state; it does not remotely erase another device or already exported backups. Restoring an old vault can roll back revocation; anti-rollback and durable acknowledgement remain open. No automatic storage, key distribution, PIN UI, OS-backed keys or reconnect implementation.

Session proof signs a fresh transcript digest, signer/recipient IDs and offer/answer role; verification uses the pinned public key. The proof primitive is not yet connected to WebRTC. Freshness, one-use challenge enforcement, downgrade resistance, capability negotiation and reconnect state machine remain integration gates. Tests exercise actual cryptography and seal/open roundtrips, wrong passwords and tampering, transcript binding, peer revocation, stale clear and permission checks. Existing transport tests remain mandatory. No production claim or public release.

## Authenticated renewed session — experimental candidate
A caller can instantiate the WebRTC Peer with an already unlocked vault and expected pinned peer ID. The invitation still requires an explicit exchange (no discovery or automatic signaling). Both roles negotiate paired-v1 with their expected identities and bind them, the fresh random invitation ID and both SDP descriptions to the existing transcript digest. Both devices sign and verify this digest with the pinned keys, using opposite roles. Paired mode rejects manual confirmation and missing/incorrect paired capability; normal mode rejects paired invitations rather than silently downgrading. Frames are serialized with a bounded queue, and proof replay on a fresh session must fail. Existing authorized per-peer keys and records initialize the session; subsequent transport changes remain in memory only. Vault snapshot is supplied by the caller, no passphrase or private key travels in a token. Caller must close a session when revoking a peer and persist authorized changes atomically before using a renewed session; this is not yet implemented. No automatic discovery, durable acknowledgement, storage integration, offline reconciliation or UI. Restored-vault loopback tests in both browser engines verify proof, initial cleared state, advancing sequence and rejection of replay/downgrade. The test uses explicitly provisioned identities and media keys; physical-device acceptance and audited protocol remain open.

## Authorship, license and optional remote access
New original Connect/VPN development uses AGPL-3.0-only; earlier Apache/GPL grants remain effective. AIO is the public author signature, aio@sdev.ch the official contact. Optional remote access must preserve user consent and authorized device boundaries; no commercial relay or payment service on GitHub Pages. Commercial use under the AGPL is permitted; alternative permissions beyond existing grants require agreement from relevant rights holders. VPN dependencies must be assessed before integration. No remote-access implementation is claimed here.
