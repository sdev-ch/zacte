# Zacte — core product first

Owner decision, 2027-01-01. Copyright © 2027 AIO — https://aio.sdev.ch/ — aio@sdev.ch.

## Active scope: 0.1.5
Prioritize a useful, intuitive, free base product: Player, Browser, Remote and local Connect. No obligatory account, paid hardware, remote gateway or VPN for ordinary use. Prioritize local device association, dependable playback, recovery, library management, cross-device continuity within the local network, accessibility and actual installation/device acceptance. Preserve the existing graphic contract and all security and distribution gates. Adoption through utility, not addictive engagement or imposed notifications.

## Zacte Connect — independent local protocol
Owner decision, 2027-01-02: Zacte Connect is the official device discovery, association, media handoff and remote-control protocol. Do not link a Google Cast or Chromecast SDK into official applications. Preserve existing authenticated local commands, compatible receivers, QR pairing, saved device associations and catalog access; develop cross-device playback checkpoints in the same protocol family. No claim of support for unmodified third-party Chromecast receivers. Browser, Player and Remote must be able to evolve independently of external Cast SDKs. Independence from Cast does not imply absence of third-party libraries or operating-system dependencies.

## Deferred, separate commercial exploration
Retain the experimental WireGuard work on feat/connect-private-vpn (lab validated in run 53203041967). Do not merge it into the core delivery or advertise it as available. Future AIO hardware/service exploration may include a preconfigured home gateway, portable computing appliance or Zacte Box, with optional remote access, no unnecessary user installation, and a simple setup. An ordinary storage stick cannot act as an autonomous server; choose hardware only after functional and security requirements are known. No pricing, release date, hardware purchase or remote service commitment authorized. Review the license scope of any commercial hardware or software independently; no removal of AGPL rights.

## Official distribution and authorship
Consumer landing: platform-specific installable APK/EXE and immediate Web access, clearly marked Preview. No source or standalone Web archive marketed there. Preserve GitHub access to the complete applicable corresponding source and necessary build/install scripts under AGPL-3.0-only and historical grants; do not make the legitimate build deliberately difficult, withhold required materials, or claim that compliant commercial redistribution is prohibited. AIO may keep official signing private keys, credentials, and genuinely independent internal commercial tools private, subject to applicable source and installation-information obligations. Preserve copyright and required notices; use public AIO attribution and official site, not the civil identity. Distinguish official signed releases from third-party builds; no claim of registered trademark. Do not compromise security by embedding secrets in binaries or source.

## Next execution order
1. Close the actual dependency/corresponding-source/notice inventory that blocked release 53197700561. Do not bypass the gate.
2. Validate base installation, playback and recovery on actual devices, retain the 288-case Player geometry regression suite and verify the published landing.
3. Integrate the tested encrypted local Connect store into a deliberately authorized session lifecycle; test restart, revocation and synchronization without WAN dependencies.
4. Complete Windows Browser and remaining core platform functionality according to the owner acceptance register.
5. Only after core acceptance, revisit commercial hardware and remote access.

Latest public landing deployment 53203234865 passed stage and deployment for the revised scroll motion and platform selector. This does not certify physical-device UX or clear the separate new-binary license gate.

References: https://www.gnu.org/licenses/agpl-3.0.html (sections 1, 6, 13); https://github.com/sdev-ch/zacte/actions/runs/53203234865 ; https://github.com/sdev-ch/zacte/actions/runs/53197700561

## Zacte Protocol — mandatory evolution and release discipline (2027-01-02)
Zacte Connect is the user-facing product; Zacte Protocol is the original open protocol family for association, discovery, control, media handoff, continuity and future private library replication. No mandatory central server, public blockchain or currency. Use bounded authenticated records, conflict resolution and explicit device trust; avoid replicating private identity keys. Aim to recover playlists, favorites, transfer histories and settings from an authorized device or encrypted user-controlled backup (USB/NAS/personal cloud). Design authenticated reconnection without user re-pairing, no automatic playback or command replay. Distinguish native LAN recovery from WebRTC signaling; browser-only discovery requires a compatible local transport.
Every validated user-visible capability must update landing, linked product/status pages, guide and release notes. Use original restrained monochrome staged SVG storytelling, viewport-triggered, responsive and reduced-motion safe. Promote exact verified preview revision and regenerate links only from actually published artifact metadata; never advertise internal CI artifacts as public releases. Preserve prior working downloads, AGPL compliance and test evidence. No claims of unverified competitive superiority. Simplicity for the user; engineering complexity behind the interface.

## Optional wide-area device transport — feasibility decision (2027-01-02)
Owner proposes a scoped Zacte-to-Zacte Internet tunnel between previously paired devices (e.g. mobile data and home Wi-Fi). This is distinct from the deferred general-purpose VPN/home gateway business exploration above. Investigate as a future optional Zacte Protocol transport; preserve LAN-first behavior and independent local delivery. Remote access is off by default, requires explicit extra receiver-side permission per trusted peer and operation, and never exposes the existing LAN ports to the Internet. No claim of universal direct connectivity, mandatory account, relay-free connectivity on all networks, or delivered functionality. See [remote transport feasibility](ZACTE-PROTOCOL-REMOTE.md). No public product claim until actual acceptance tests and release review.

### Private library replication
Initial isolated signed list/favorite/member replica and security tests are in development. See [ZACTE-PROTOCOL-LIBRARY.md](ZACTE-PROTOCOL-LIBRARY.md). Do not market full restoration before source import, membership, persistence and physical acceptance are validated.
