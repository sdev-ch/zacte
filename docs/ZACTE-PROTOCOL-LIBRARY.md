# Zacte Protocol — private library replication
2027-01-02 · AIO · isolated development candidate.

## Product objective
A user's associated screens should recover their selected playlists, favorites, transfer history and preferences without a central account. A new installation must be explicitly admitted by a trusted device or restore a user-controlled encrypted backup. Identity private keys and account credentials must never be blindly copied. This is a replicated data register, not a blockchain.

## First implementation
The isolated library replica models named lists, favorite references and list memberships. Random 128-bit group/media/list identifiers are not derived from provider URLs. Each canonical record is signed by its originating P-256 member key. A replica accepts only signatures from a locally supplied, already authenticated membership map for one group; a remote record cannot install a new trusted key. There is no network or storage adapter yet. List deletion hides its memberships. A removed list ID must not be reused by future UI; recreate with a fresh ID.

Each record has a logical sequence, actor ID and tombstone. Merge selects the greatest sequence; concurrent deletion wins before actor-ID tie-break. Identical signed records are idempotent, conflicting content under the same actor/version/item is rejected. All records are verified before a new snapshot is returned. Capacity is limited to 512 keys including tombstones; no silent eviction. A newer explicitly signed edit can supersede an older tombstone; this is not permanent revocation. The current prototype does not prevent a compromised authorized member from issuing large counters or conflicting changes to different items.

## Security boundary and next implementation
Do not publish or load this module in the Player. The next layer must bind member public keys to the existing vault, introduce authenticated group membership changes and revocation epochs, protect snapshots with encryption and atomic persistence, and define counter recovery and anti-rollback. No raw media URL, account, cookie, token, credential, command or device private key is present in the schema. Human-readable labels are private and will require encrypted transport. This first metadata replica cannot reconstruct the actual playable sources or full configuration; those need a separately authorized source model, safe import and user-controlled restore. No automatic media playback or command replay. Transfer history and settings are separate future schemas.

## Acceptance
Run `node --test tests/connect-library-replica.test.cjs`. Tests exercise three logical replicas, concurrent edits, repeated delivery, deletion vs concurrent rename, stale snapshots, forged signatures, unknown identities, group isolation, malformed data, capacity and equivocation. No physical device, network, encrypted persistence, complete restoration or independent security audit is implied. Publication of user-visible functionality requires the existing security and release gates.
