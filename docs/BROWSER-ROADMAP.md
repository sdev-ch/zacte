# Zacte Browser — delivery gates, 0.1.4

## Product direction
A standalone Android browser based solely on GeckoView, with the ability to hand off explicitly selected compatible media to Zacte Player. Mobile first; Windows browser is a later phase. A single plain Z identity, dark/light/system, French/English, original AIO signature. No promotional feed, no unnecessary UI, no advertising added by the product.

## Verified baseline
- Source 581294e944fe5c3200ef684f534c80e684aebeb7, run 52387317985: ARM64 APK 118,357,223 bytes, build and Android 15/16 x86_64 smoke passed. Native home/light/dark/About captures are CI artifacts. Not physical ARM64 evidence.
- Run 52387269187: public site deployment and suite web/Android/Windows plus ten Android runtime groups succeeded. This includes the legacy browser reference; the GeckoView gates are separate.
- Run 52380572689: real Java TCP client, desktop companion, production Player renderer and controlled WebM decode. Not a physical Windows/TV test.
- Public preview is distinct from consumer acceptance.

## Delivery order and gates
1. Browser shell: real tabs, search, back/forward, bookmarks/history with local controls, keyboard/insets, accessibility, rotation, and no loss of user state. Verify native screenshots on both API levels and physical devices.
2. Media evidence: distinguish media responses, decoded local playback, exact source identity, eligibility and receiver compatibility; measure precision/recall and delay on authorized fixtures. Never turn restricted/private source evidence into an exportable link. General discovery remains unfinished.
3. Connect: explicit user choice, session-only reuse of a confirmed receiver with forget/change, fresh authentication on every send, no credential export. Verify actual receiver decode and progression, timeout and rejection. Current manual link path is experimental; automatic selection is limited to the project's own reference.
4. Protection: accurate block counts and per-site controls; no universal ad blocking claim. Regression tests for ordinary browsing and legitimate login.
5. Release: exact source, actual size, signature, public download and checksum, physical ARM64 and real Windows/TV acceptance. Stable signing/upgrade path must be solved before consumer release.

No feature is accepted on compile alone. No percentage of completion without a measured test denominator. New versions require explicit approval.
