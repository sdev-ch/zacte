# Zacte — Public filter data (0.1.4)

The objective is efficient, local network and cosmetic filtering before advertising
resources consume bandwidth, CPU and memory. A large block counter alone does not
prove a readable page. Psychologies.com and Obfusgated remain physical test cases.

## Data source and automatic maintenance

`filter-sources.json` defines five official subscriptions, provenance, license,
attribution and minimum expected size. `scripts/filter-sync.py` downloads them
as unmodified text data, checks origin, UTF-8, header, size and rule count, and
produces a SHA-256 manifest. The workflow runs every six hours, on relevant
maintenance changes, and manually. Only a complete validated snapshot is pushed
to the separate `filter-data` branch. Unchanged data does not create a commit.
An upstream failure leaves the last published snapshot unchanged.

Public consumer endpoint (available only after the first successful run):
https://raw.githubusercontent.com/sdev-ch/zacte/filter-data/snapshot/manifest.json

Consumers should resolve the branch to an immutable commit before reading the
manifest and its files, verify each SHA-256 and activate the whole validated set
atomically. These hashes establish internal integrity, not independent upstream
signatures. The filter data branch is separate from APK releases.

## Integration decision

Prefer a maintained engine supporting ABP syntax and exceptions rather than
a home-grown host denylist. Evaluate Ghostery Adblocker (MPL-2.0) and uBlock
Origin against the actual GeckoView WebExtension APIs, performance and license
notices. Use EasyList, EasyPrivacy and Liste FR as initial candidates. Annoyance
and engine-specific lists are optional: respect their different syntax,
exceptions, supported scriptlets and user settings. Never evaluate downloaded
list lines as arbitrary JavaScript. The updater does not enable any rule on
devices yet; the runtime engine, cached atomic refresh, per-site controls,
rollback and physical regression tests are separate acceptance gates.

Other maintained sources for evaluation:
- https://github.com/AdguardTeam/AdguardFilters
- https://github.com/hagezi/dns-blocklists
- https://github.com/ghostery/adblocker

Avoid duplicating overlapping lists unnecessarily. Keep network filtering and
cosmetic filtering complementary; do not kill unrelated page scripts or media.
No claim of universal blocking, performance improvement or 100% benchmark score
until measured.
