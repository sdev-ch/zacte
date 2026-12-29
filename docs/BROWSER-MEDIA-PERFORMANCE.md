# Bounded playback observation

Previous implementation rebuilt a bounded DOM inventory at every 250 ms playback sample. This change separates inventory refresh (2 seconds, same existing walk budget) from playback sampling (250 ms, at most 32 retained players). Standard media lifecycle events add hints to the bounded inventory; no event alone can confirm playback. Detached elements are removed; an active new player can replace an inactive entry when full. No new network permissions, source export or transfer eligibility.

Diagnostics send immediately on state changes and at most once per second for position-only updates. A stall longer than 750 ms breaks accumulated progression. Deterministic tests verify five walks over 10 seconds instead of forty, bounded entries, event-only discovery, cleanup, diagnostic throttling and sparse-progress rejection. This is an algorithmic work-count reduction, not measured battery, CPU or native recognition latency.

Native API 35/36 tests and actual screenshot review remain mandatory. Prior native recognition baseline from run 52406298409: 6.938 s (API 35) and 4.428 s (API 36) for redirected MP4; 2.792 s and 2.839 s local-only playback with no exact match. Do not compare a deterministic mock with these measured device-emulator values. General automatic transfer and physical receiver acceptance remain open.
