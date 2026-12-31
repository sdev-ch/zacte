<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Zacte — product charter and system scope

**Zap And Control Time & Entertainment.** The end of endless. The right to zap.

Zacte is a personal, interoperable multimedia environment, not a browser company, a streaming subscription, a social feed or a content provider. The user brings their chosen television, films, radio, audio, local files and compatible online media. The TV may be the shared entertainment screen; a phone may be a communication device, remote, or player by choice.

## Experience contract
Choose, watch/listen, switch, pause, stop and leave are first-class actions. No infinite feed imposed by Zacte, no added advertising or attention monetization. User-controlled, transparent and reversible filtering and family preferences; no imposed ideology. A calm, accessible interface with optional diagnostics. No account needed for local use. Interoperability and privacy by design.

## Products and responsibilities
| Product | Scope | Engineering direction |
| --- | --- | --- |
| Player | TV, radio, films, personal library, guide, multiview | Native Android/TV Media3, web/Windows compatible engines |
| Browser | Navigate, observe media, correlate playback with source, offer explicit actions | GeckoView only as target; earlier WebView reference retained for regression evidence |
| Remote | Select media, control playback and browse paired devices | Authenticated local transport; clear receiver state |
| Connect | Device discovery, pairing, session lifecycle and receiver handoff | Shared protocol; standard Google Cast when supported, private LAN receiver |
| Signal | Quality diagnostics and optional audio/video improvements | Original content remains default, measurable optional processing |

## Media decision pipeline
Navigation -> network and response evidence -> MIME and bounded format evidence -> independent DOM/player progress -> exact source correlation -> policy and freshness -> user selection -> authorized receiver handoff -> receiver acknowledgment and playback confirmation.

Zacte is content-neutral: the user's active browser session, account choice and media choice are not grounds for excluding local playback or discovery. Public cache/CORS evidence applies only to independent automatic link handoff, not to what users may watch. Explicitly provided temporary HTTPS media links are accepted for local native playback and user-selected encrypted handoff to a paired receiver. The full URL is sent with its parameters; no automatic export of browser session credentials. Never confuse durable-library eligibility with explicit playback eligibility. Session-preserving presentation/casting should use supported platform or receiver mechanisms without automatically copying account credentials. Protected playback remains subject to the platform's actual technical capabilities.

Observed requests are not proof of decoded content; a manifest is not a playable video by itself; a same-frame hint is not exact source identity. Restricted or inaccessible content is not reconstructed. No credential export. Separate ordinary browser playback, candidate eligibility and receiver success.

## Shared platform
Version 0.1.4, common compatibility contracts, original AIO signature, Zacte monochrome identity with restrained functional green (see [permanent design charter](../DESIGN.md)) and localization from inception. Preserve installed app identity and pairing protocol until separately validated migration. Do not introduce parallel consumer browser engines. Keep benchmark and test fixtures distinct from production features. Do not market experimental features as released.

## Delivery
One public repository and website. Every public downloadable binary has a published release, checksums, source provenance and clearly labeled platform/ABI. CI artifacts are developer diagnostics, not public downloads. Native device, emulator and controlled fixture evidence remain distinct. See [quality gates](QUALITY-GATES.md) and [distribution](DISTRIBUTION.md).

AIO — human engineering, AI-assisted development, open source.

## User agency — permanent product and communication principle
Owner direction, 31 December 2026. Zacte gives power back to the user, not to the software. The user chooses their own media, lists, order, devices, time and backup location. Zacte supplies tools, not an imposed catalogue or recommendations. Choosing, zapping, organizing, restoring, sharing privately, pausing, stopping and leaving are user decisions. No forced account, cloud, sync, feed or autoplay. Local-only use remains complete. Private synchronization and recovery require explicit consent and clear controls; no configuration loss or unsupported success claim. Keep engineering complexity behind simple and accessible interactions. Communicate this philosophy before technical features; distinguish proven behavior, experiments and future goals. Use approved Zacte identity and slogans; do not claim exclusive innovation, perfect security or superiority without evidence.

**Engineering maxim:** Complexity in the protocol and technology; freedom and simplicity in the user's hands. The selected library scope governs zapping; the all-channels route remains explicitly accessible. Never silently broaden a user-selected collection.
