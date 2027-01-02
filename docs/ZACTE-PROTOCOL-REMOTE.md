# Zacte Protocol — optional Internet transport feasibility
2027-01-02 · AIO · proposal, not implemented or released.

## Goal and boundary
A previously paired phone on 4G/5G may reach an authorized Zacte TV on home Wi-Fi without new pairing. The user can send a media reference, exchange playback checkpoints, and optionally control playback under independently granted permissions. No unrestricted LAN access, proxy, VPN, port forwarding by default, wake guarantee, automatic playback or remote execution. The receiver must be online and available. Existing LAN behavior remains the default and works without Internet.

## Feasibility and current baseline
The current Web implementation uses RTCPeerConnection with iceServers:[] and restricts invitation candidates to host type. Native LAN uses private-address discovery and authenticated local commands; its HTTP/TCP endpoints must not become public Internet listeners. Do not reuse a LAN pairing token as a WAN credential. A new transport needs fresh authenticated session proofs, endpoint authorization and signaling, not merely an iceServers setting.

Use standard ICE (RFC 8445), STUN and optional TURN (RFC 8656) for WebRTC transport, rather than inventing cryptography or a NAT traversal algorithm. Prefer viable direct paths, including IPv6 when available. Direct reachability is not guaranteed behind CGNAT, restrictive firewalls or different address families. Automatic rendezvous needs a reachable signaling mechanism; a manually exchanged offer is a useful first lab step, not automatic reconnection. Evaluate user-controlled rendezvous or an explicitly enabled minimal open-source service with short-lived encrypted envelopes and bounded metadata retention. STUN is not a media relay. Optional user-selected/self-hosted TURN can relay encrypted packets if direct paths fail. No silent relay fallback or claim of zero infrastructure for every WAN connection. No mandatory AIO account. Do not configure any external endpoint without explicit authorization.

## Trust and consent
1. Initial local association verifies cryptographic identity. WAN disabled by default and unavailable to unpaired peers.
2. Receiver separately grants WAN capabilities to a named pinned identity: checkpoint exchange, media reference delivery, optional control. Default remote incoming reference requires receiver approval; user may explicitly grant limited persistent permission. Scope, expiration and revocation are checked at session admission and each operation.
3. Bind both identities, transport class, capabilities, fresh nonces, session and expiry to the authenticated transcript. Reject downgrade from WAN to LAN policy, replay, mismatched identities, expired grants and stale vault handles. IP address, shared Wi-Fi name, private-address candidates or discovery packets alone do not prove local trust.
4. Encrypt commands and data end to end with established reviewed transport primitives; no new cipher. Revalidate permission after path changes and close or suspend on revocation. Keep signing keys in platform secure storage where feasible; browser and background lifecycle constraints need distinct review.
5. No arbitrary URL fetching or credential forwarding. WAN media reference validation must prevent SSRF, including redirect/DNS rebinding and access to loopback, link-local, private infrastructure and metadata endpoints. No sharing cookies, authorization headers, DRM secrets or provider access rights. Remote reference handoff and authorized actual media retransmission are separate features.

## Media and lifecycle
Prefer sending a reference that the receiving Player can lawfully fetch itself. This saves mobile data and avoids routing the stream through the phone. Actual media tunneling is optional future work, subject to bandwidth, source access, rights and codec constraints. A sleeping TV, suspended browser or offline home network cannot guarantee delivery; only explicitly staged, bounded data may remain pending. Do not replay old play/stop/volume commands on reconnection. Receiver shows local/remote mode and can disable WAN immediately. No promotion notifications.

## Staged implementation
A. Preserve the existing tested LAN path. Build an isolated remote permission model and negative tests (revocation, replay, expiry, transport downgrade, no implicit permission from pairing).
B. Lab test direct Internet WebRTC over independently routed networks using explicit signaling and permitted infrastructure. Review privacy and network metadata.
C. Evaluate automatic authenticated rendezvous, optional relay and network transitions. Browser, Android, TV and Desktop acceptance must be separate; background/wake support is platform-dependent.
D. Integrate scoped operations only after threat review and real network tests. Keep preview distribution and public copy tied to exact passed acceptance, no claim of universal reachability.

## Acceptance scenarios
- Same Wi-Fi remains usable when Internet or optional rendezvous is unavailable; no WAN traffic when disabled.
- Phone on mobile data and TV on home Wi-Fi; direct path when supported; explicit relay selection when necessary; honest unreachable state otherwise.
- Unauthorized phone, wrong identity, expired/revoked permission, malformed frames, duplicate command, changed path, private URL and redirect targets rejected.
- Remote media reference arrives with correct destination and consent; no autoplay unless explicitly authorized. Confirmation distinguishes delivered from played. Power-off and network-switch behavior verified.
- Review actual bandwidth, latency, battery, background availability, metadata exposure and all relevant open-source licenses.

## Standards
- https://www.rfc-editor.org/info/rfc8445/
- https://www.rfc-editor.org/info/rfc8656/
- https://www.rfc-editor.org/info/rfc8835/
- https://webrtc.org/getting-started/peer-connections

This proposal does not enable WAN networking, select a service, expose a port, authorize paid infrastructure or certify security. General VPN and commercial hardware remain separate.

## Stage A implementation — admission candidate
The sealed vault now holds optional incoming WAN checkpoint grants per already-bound peer and media, off by default, expiring in at most 30 days. Regrant creates a new identifier; forgetting a media or peer removes its grant. Revoking WAN alone preserves LAN pairing. A domain-separated P-256 proof includes sender, receiver, media, permission identifier, actual-handshake digest (to be supplied by a trusted future adapter), random receiver nonce, Internet transport class, checkpoint operation and expiry. The isolated admission object consumes a challenge once, rechecks the current vault, bounds the admitted session to ten minutes and rejects operations outside the selected scope. No LAN proof fallback. No Internet socket, signaling, ICE configuration, UI or operation dispatch is connected to this candidate. Future adapters must enforce the check immediately at each operation, handle concurrent revocation/clock changes and independently validate both ends. Whole-vault rollback, compromised origin and wall-clock manipulation remain limitations. Tests are included in npm test; CI pending. Also fixed Android API 23 compatibility of the native saved-screen recovery callback without disabling lint or changing its behavior.

The browser integration regression exercises the actual encrypted IndexedDB store: deny before opt-in, persist and reopen the grant, sign a fresh receiver challenge with a separate pinned identity, reject reuse and transport mismatch, revoke WAN from an independent browser tab, then reject the stale admitted session while preserving the LAN checkpoint. Chromium and Firefox CI are required. The signing identity in this test is a synthetic fixture; no real WAN path is exercised.

## Stage A — mutually verified admission and scoped checkpoint dispatch
Receiver signs a domain-separated challenge; sender checks the pinned receiver, expected session digest, recipient and key before responding. A successful admission exposes only bounded, ordered checkpoint dispatch. The mutation rechecks the grant identifier and deadline in the same CAS-backed vault operation as the record. A competing revocation invalidates stale handles; no arbitrary URL, commands or generic socket access. A record commit is not yet a wire delivery acknowledgment. The future authenticated channel must supply the actual transport transcript, enforce ordered delivery and close on error; this candidate is not wired to a network. Grant expiry during sealing/commit and revocation concurrent with an already committed operation are not instantaneous cancellation guarantees. Whole-vault rollback, wall-clock manipulation and compromised origin remain outside guarantees. Continuous security gate added; new CI pending.

## Stage B — isolated direct transport laboratory
`lab/connect-private-transport.js` establishes a reliable ordered WebRTC data channel and binds the mutually signed admission to the exact offer and answer SDP plus roles and selected pairwise key. It refuses relay candidates, has no default ICE services and accepts only an explicitly supplied STUN endpoint in laboratory configuration. The receiver must grant access before starting ICE. The only application payload is a local-origin finite playback checkpoint; a receipt follows the sealed receiver commit. No URL forwarding, generic tunnel, playback control or automatic pending delivery. Bounded messages, handshake and receipt deadlines; network failure closes the session, no fallback. Manual signaling remains. Tests use actual Chromium/Firefox data channels and separate IndexedDB vaults on one host, including revocation from another tab. This is not proof of connectivity across independent networks, nor a public product feature. No external endpoint configured or contacted by the test. Production entries remain isolated. CI pending.
