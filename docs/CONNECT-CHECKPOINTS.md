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
