<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Zacte — product charter and system scope

**Zap And Control Time & Entertainment.** The end of endless. The right to zap.

Zacte is a personal, interoperable multimedia environment, not a browser company, a streaming subscription, a social feed or a content provider. The user brings their chosen television, films, radio, audio, local files and compatible online media. The TV may be the shared entertainment screen; a phone may be a communication device, remote, or player by choice.

## Experience contract
Choose, watch/listen, switch, pause, stop and leave are first-class actions. No infinite feed imposed by Zacte, no added advertising or attention monetization. User-controlled, transparent and reversible filtering and family preferences; no imposed ideology. A calm, accessible interface with optional diagnostics. No account needed for local use. Interoperability and privacy by design.

## Cultural vocabulary — zacter / Zact it

French: **zacter** (verb), « je zacte », « zactez-le », « zacté ». English: **to zact**, **Zact it.** Coined brand vocabulary, combining *zap* and *act*: deliberately choose the media or useful stream you want and leave surrounding noise behind, preserving time and attention. It is not a demand to reject advertising, creators or platforms. Respect content creators and authorized access; reduce visual clutter and unwanted tracking where technically possible. Ads inherent to the chosen content are not automatically removed. User-selected filtering, source identification, direct playback and private organization are distinct capabilities; never promise universal media extraction, tracker blocking, ad removal or cross-device synchronization without evidence. No new button or compulsory behavior is implied by this cultural expression.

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
