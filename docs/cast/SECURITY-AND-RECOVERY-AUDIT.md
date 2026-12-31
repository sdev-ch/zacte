# Private universe — security and recovery audit
2026-12-31. Source review of 0e7bfae7295ccaf33bd52b3aa3a8a6ed51913bbb, not a penetration test or certification. Product 0.1.5 unchanged. No external cloud account or real user data accessed.

## Verified findings
- P0 Restore false success: web/app.js restore and restoreVault replace active config, ignore persist() failure and announce success. Staged patch restores in-memory state and suppresses success on false return. Native crash atomicity and runtime tests remain open. Ordinary Web persistence retains only publicConfig; a private vault unlock is not durable recovery of all private sources.
- P0 Existing manual vault uses zapnoria-vault-1, PBKDF2-SHA256 310000 iterations, AES-256-GCM, fresh salt and IV, 12-character minimum passphrase. Preserve legacy import; review KDF and versioned parameters. Do not automatically upload whole vault or credentials.
- P0 web/core.js hasCredentials matches selected query names and path patterns only. It cannot guarantee absence of opaque tokens. Require explicit field/source classification for backup and sharing; keep local playback behavior.
- P0 Native receiver-wide key and partially unencrypted authenticated commands do not suffice for private multi-peer membership; Web pairing is ephemeral. New replication disabled until reviewed per-device identity, scoped authorization, transport, rekey and cross-platform tests.
- P0 Research merge regex coerces actor/item arrays to strings; staged strict string checks and negative cases. Model remains test-only, without authentication, causal gaps or secure journal.
- P1 Web localStorage tied to origin and subject to clearing; consider persistent IndexedDB, never substitute it for backup. Preserve native read failure guard.
- P0 Encryption alone cannot prevent stale backups, partial writes, malicious deletion, or concurrent overwrite. Require authenticated checkpoints and independent generations.
- P0 Existing failed CI (Connect Web, QR and TV emulator) remains an independent release blocker. No research work bypasses Player validation.

## Threat controls required, not yet implemented
| Threat | Mitigation and required evidence |
|---|---|
| LAN impersonation / QR interception | Reviewed handshake, transcript-bound identity, short-lived invitation; wrong-peer tests |
| Revoked/stolen device | Per-scope grants, authenticated membership epoch, rekey; quarantine stale writes; no remote erasure promise |
| Concurrent edits and rank collisions | Separate contiguous operation sequence from Lamport clock; reviewed CRDT, conflict UI, remove-wins, delivery permutations |
| Replay / rollback / counter jumps | Authenticated checkpoints, bounded counters and local trusted frontier; fresh install cannot prove newest state without independent evidence |
| Crash / storage full / partial import | Verify and stage before transactional durable commit, retain old config, fault injection |
| Lost keys | Trusted peer transfer or separately stored high-entropy recovery secret; no service backdoor |
| Cloud leak / public sharing | Client-side authenticated encryption, independent key, opaque filenames, no public links |
| Cloud deletion / corruption / ransomware | Independent versioned encrypted snapshots, retention, readback, offline export |
| Secret URLs / logos / EPG / provider credentials | Field and source allowlist, placeholders for non-exportable sources, explicit reauthorization, no auto-fetch |
| Malicious file / oversized input | Strict schema and size limits before KDF/parse/allocation, no executable payload or unsafe decompression |
| XSS / compromised endpoint / dependency | Origin isolation, CSP, provenance, dependency review, platform keystore; compromised endpoints remain a residual risk |
| Privacy / deletion | No history or credentials in ordinary backup, safe compaction, disclose old-copy retention |
| Playback hijack | No autoplay after sync/restore, zap only in selected list, never fallback to imposed catalogue |
| Availability | Complete local-only operation, optional cloud, last verified backup status, manual recovery |

## Release evidence
Threat review, cross-language vectors, malformed input, fault injection, physical clean-install recovery on TV/Windows/mobile/Web and independent security review. Wrong key, tampering, quotas, offline provider, conflicting/stale snapshots, revoked peer, all devices lost and key lost. Inspect files, logs, errors and metadata for leaks. Provider may observe ciphertext size/timing/account; cannot guarantee all flaws found. All gates open. References: https://cheatsheetseries.owasp.org/cheatsheets/Cryptographic_Storage_Cheat_Sheet.html ; https://cheatsheetseries.owasp.org/cheatsheets/Key_Management_Cheat_Sheet.html ; https://www.rfc-editor.org/rfc/rfc9106 ; https://developer.mozilla.org/en-US/docs/Web/API/Storage_API/Storage_quotas_and_eviction_criteria .
