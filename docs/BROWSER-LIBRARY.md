# Browser local library

Favorites are explicitly saved, capped at 100. History is opt-in (default off), capped at 200 and cleared when disabled. Both stay in app preferences; no sync, telemetry or credential transfer. Only HTTPS URLs with no userinfo, query or fragment are persisted. This conservative policy excludes search result addresses and many legitimate query-based pages; review usability later without storing secrets. Clearing these lists does not erase Gecko cookies, cache or browsing state; do not claim private/incognito mode. Tests cover deduplication, bounded storage, persistence, deletion and rejected inputs. Native UI and physical acceptance remain pending.

Tab manager baseline: a83608f06e73f95a6fc8a909843eed3df4576bd8, build and Android 15/16 smoke passed in 52396474315, 118,367,283-byte ARM64. Keep that evidence separate from this change. The media status now expires exact-source confirmation independently from unrelated local playback.
