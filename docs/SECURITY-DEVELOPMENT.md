# Security as part of development — Zacte Protocol
2027-01-02 · AIO
Every revision must preserve threat boundaries and pass automated positive and negative tests. This is a continuous internal engineering process, not independent certification.

| ID | Threat | Required test |
| --- | --- | --- |
| SEC-CON-01 | Unknown or wrong identity | Pinned identity proof, wrong signer/recipient rejected |
| SEC-CON-02 | Replay, cross-transport downgrade | Fresh challenge, distinct signed domain, one-use admission and ordered frame counter |
| SEC-CON-03 | Permission escalation | Media-bound grant, expiry, no generic remote command, strict checkpoint schema |
| SEC-CON-04 | Revocation race | Verify live grant inside the same CAS-backed mutation; stale handle fails; no receipt before commit |
| SEC-CON-05 | Data disclosure | No URLs, secrets, library IDs or labels in checkpoint messages; encrypted vault and bounded data |
| SEC-CON-06 | Unexpected external transport | Existing LAN-only transport unchanged; WAN candidate not loaded by production entrypoints |
| SEC-CON-07 | Rollback, compromised origin, clock manipulation | Document residual risk; independent review before WAN enablement |

The reusable security workflow runs alongside ordinary builds on release/0.1.5 and Web previews. Publication must depend on success of the entire exact-revision workflow, including security. Technical builds may proceed even if an audit fails. Maintain existing native runtime and license distribution gates. Each new public feature requires updated localized site, guide, release evidence and verified links. Do not publish claims for a lab-only component.
Before every protocol promotion: review new interfaces and third-party dependencies, inspect test evidence, verify actual transport/identity binding and document unresolved issues. Require independent review and real separate-network tests before WAN activation. No external service is selected or paid for.

References: https://owasp.org/www-project-application-security-verification-standard/ ; https://csrc.nist.gov/Projects/ssdf ; https://www.rfc-editor.org/info/rfc8445/

### Direct transport lab
The security workflow now also exercises real DTLS/SCTP data channels with independent encrypted stores in Chromium and Firefox, exact SDP-bound mutual proofs, default denial and revocation after connection. No external STUN in CI. The lab source is outside the published Web tree; the production boundary regression forbids its entrypoint. The test does not establish cross-network NAT traversal or independently audited security.

### SEC-CON-08 — signaling privacy and authenticity
Require dedicated signing domain, pinned identity/recipient, current receiver grant, short-lived one-use tickets, separate HKDF-derived AES-GCM keys for both signaling directions and authenticated ciphertext. Reject altered or replayed envelopes before applying SDP. Lab uses ephemeral WebCrypto keys; rendezvous metadata remains visible and no external service is configured. The security workflow exercises the encrypted signaling wrapper around real data channels; production entrypoints remain forbidden. Independent design review still required before exposure.

### SEC-CON-09 — explicit pending delivery
Automatic laboratory delivery is opt-in and reads only the sealed pending queue after mutual admission. Empty queue sends no frame. Exact-record correlated stored receipts clear only matching staged state; superseded/timeout retains it. Tests reconnect with ordinary and staged positions, reopen the sender vault and check that revocation still rejects writes. No production activation.

### SEC-CON-10 — library replica candidate
Require signed canonical records, authenticated local membership map, group separation, strict bounded schema, deterministic conflict resolution and retained tombstones. Tests cover three logical replicas, repeated delivery, stale state, wrong identity, malformed data and equivocation. No network, storage, credential or production UI integration. Membership revocation, counter recovery, encryption, source restore and whole-vault rollback remain open. See [library replication](ZACTE-PROTOCOL-LIBRARY.md).

### SEC-CON-10 — encrypted library persistence
Dedicated signature domain and pinned membership, fixed explicit group, bounded authenticated records, encrypted local snapshots and CAS persistence. Tests cover wrong passphrase, stale writers, record tampering, reopening and revoked peer. Fail closed on revocation; cross-database race, authenticated epoch changes, rollback protection and full source recovery remain production blockers. Laboratory modules must not load in public Player.
