# Browser engine audit — 0.1.4
Audited baseline 599152c1bd699fd634262b813971a6697953b9f7. Native API 35/36 run 52536843085 passed. Physical ARM64 freeze reported earlier has not been reproduced; no ANR trace. Scope: source review and CI evidence, not full security audit.

| Priority | Finding | Correction or acceptance |
|---|---|---|
| P0 | Recovery race on API35 in 52534877369 | Fixed baseline, fresh independent request and decoded playback now required. Stress repeated recoveries and real device ANR profiling outstanding. |
| P0 | Local playback reporting depends on extension tab association | Add bounded session-authenticated local presence with no address; restricted playback reports local-only activity, never source evidence. Test mock and native acceptance required. |
| P0 | Generic binary media responses invisible | Count explicit media requests with unknown MIME separately; never label arbitrary XHR as media or export generic addresses. |
| P0 | Extension allowlists still exist in public candidate eligibility (background.js and PublicMediaInventory.java) | Detection is separate from handoff. Direct player already probes bytes; public-source eligibility remains conservative and suffix-dependent. Future explicit public fixture-based design must independently validate source suitability. |
| P1 | Fixed 60s response correlation TTL; buffered playback outlives network requests | Maintain bounded local presence independently; review per-document resource lifetimes and invalidation. |
| P1 | Media element progression can accumulate after sparse jumps | Require previous advance within 750ms; test interrupted progression. |
| P1 | MIME lists omit SmoothStreaming, Ogg, legacy aliases | Extend observation categories, not a decoder guarantee. |
| P1 | Media3 probe makes extra GET; 4096-byte bound and timeouts may fail on slow/one-use sources | Future one-connection peek/replay for eligible direct media; quantify latency and cancellation. |
| P1 | MSE, EME, WebRTC and canvas are not independent URL playback | Detect local activity when evidence exists, explicitly separate from transferable media. No reconstruction of protected or session-bound streams. |
| P1 | Android TV/PC receiver paths differ; separate builds and tests | Common capability contract, physical receiver matrix; not yet full interoperability. |
| P2 | 32 players, 2048-node per scan, all-frame polling | Keep resource caps, benchmark real PSS/CPU/frame drops, examine event-driven scheduling and background tab suspension. |
| P2 | APK includes test resources | Separate production and fixture builds, measure ABI/signing/package sizes. |
| P2 | Menus, pull refresh, accessibility | Native test coverage exists; real ARM64 interaction and contrast review still needed. |

Future format support: independent evidence tiers (network hint, unclassified binary, observed local activity, identified container, decoder-confirmed direct media, receiver-confirmed playback). Registry of versioned MIME aliases and signature recognizers; bounded parser and fallback extractor; codec capability query and optional decoder modules; unknown is an explicit state, not a false negative or success. HTTPS is transport, never a codec. Future unknown formats cannot be guaranteed playable before a compatible decoder exists. No universal claim, no new dependency, no release version bump.
