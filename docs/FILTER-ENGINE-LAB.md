# Filter engine evaluation — separate development branch

Use Ghostery's MPL-2.0 FiltersEngine as a candidate for local synchronous request
decisions. Compare the real published snapshot at commit c5868fb0ccabd6fe225c457dd45be937597b3e8b.
The lab checks rule exceptions, domain and third-party context, media non-regression,
disabled state, serialization and a browser-targeted build. Measure parse and restore
time, serialized size, heap delta and p50/p95/p99 decision latency on the CI runner.
These are not phone benchmarks.

Next integration gates: pin transitive lockfile, audit licenses and bundle source
notices, verify GeckoView webRequestBlocking support on actual API 35/36, native
per-site enable/disable before first page load, cached atomic filter refresh
with last-known-good snapshot, dedicated network block counters, cosmetic CSS
and known resource redirects, no evaluation of downloaded script text. Compare
core vs optional annoyances to avoid duplicate rules and excessive CPU/RAM.
A blocked ad script never starts; already running scripts cannot reliably be
stopped selectively, so reload the affected page with the updated engine rather
than killing Gecko or its useful media. Keep user-requested video working.

The lab does not change the shipped APK or its manifest. The engine bundle is
an evaluation artifact; no runtime registration or performance result is claimed
until checked. Upstream: https://github.com/ghostery/adblocker

## Network-only precompilation
Compare the original engine against a compressed network-only configuration retaining exception rules and disabling unused cosmetics/CSP injection and in-memory match cache. Compile only on CI; export the exact serialized core with byte length, SHA-256, dependency version and data snapshot provenance. Report parse heap separately from post-GC restore heap and external memory. These deltas are not absolute Android process memory. Preserve LAN/local hostname and IP traffic in the adapter. Before runtime shipping, verify compatibility of the generated binary with the bundled engine and audit dependency licenses. No APK change in this branch.
