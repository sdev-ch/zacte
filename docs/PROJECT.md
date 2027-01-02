<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Zacte — product charter and system scope

**Zap And Control Time & Entertainment.** The end of endless. The right to zap.

Zacte is a personal, interoperable multimedia environment, not a browser company, a streaming subscription, a social feed or a content provider. The user brings their chosen television, films, radio, audio, local files and compatible online media. The TV may be the shared entertainment screen; a phone may be a communication device, remote, or player by choice.

## Experience contract
Choose, watch/listen, switch, pause, stop and leave are first-class actions. No infinite feed imposed by Zacte, no added advertising or attention monetization. User-controlled, transparent and reversible filtering and family preferences; no imposed ideology. A calm, accessible interface with optional diagnostics. No account needed for local use. Interoperability and privacy by design.

## Cultural vocabulary — GO ZACTE.

**Zacte** (final E invariant in every language), **GO ZACTE.**, **LESS NOISE. MORE CHOICE.** French: **zacter**, « je zacte », « Zactez-le. », « zacté ». Definition: « Prendre le flux qu’on a choisi, sans subir ce qu’il y a autour. » English: take the stream you choose, without having to put up with everything around it. Zacte combines zap + act. Use the name for a concrete user-directed action or an invitation to explore, with descriptive action labels. It is not a claim that every source can be extracted, every ad removed, or all tracking prevented.

## User choice and first installation

No optional filtering or sounds enabled by default for new installations. Offer equally easy accept-all, refuse-all and individual choices for supported optional controls; permit skipping. Persist choices locally, let users revise them in settings, and never make optional filters a condition for playback. Browser blocking (ads, tracking, popups and other distractions) must be discreet, independently configurable and reversible; retain essential browser security protections and respect authorized access. Never create a nonfunctional control or bypass content protection. Official demonstrations use only original or lawfully authorized media. This is a normative product contract; implementation and acceptance are tracked separately.


## Products and responsibilities
| Product | Scope | Engineering direction |
| --- | --- | --- |
| Player | TV, radio, films, personal library, guide, multiview | Native Android/TV Media3, web/Windows compatible engines |
| Browser | Navigate, observe media, correlate playback with source, offer explicit actions | GeckoView only as target; earlier WebView reference retained for regression evidence |
| Remote | Select media, control playback and browse paired devices | Authenticated local transport; clear receiver state |
| Connect | Device discovery, pairing, session lifecycle and receiver handoff | Zacte Protocol; authenticated private LAN, optional WAN candidate (not enabled) receiver |
| Signal | Quality diagnostics and optional audio/video improvements | Original content remains default, measurable optional processing |

## Media decision pipeline
Navigation -> network and response evidence -> MIME and bounded format evidence -> independent DOM/player progress -> exact source correlation -> policy and freshness -> user selection -> authorized receiver handoff -> receiver acknowledgment and playback confirmation.

Zacte is content-neutral: the user's active browser session, account choice and media choice are not grounds for excluding local playback or discovery. Public cache/CORS evidence applies only to independent automatic link handoff, not to what users may watch. Explicitly provided temporary HTTPS media links are accepted for local native playback and user-selected encrypted handoff to a paired receiver. The full URL is sent with its parameters; no automatic export of browser session credentials. Never confuse durable-library eligibility with explicit playback eligibility. Session-preserving presentation/casting should use supported platform or receiver mechanisms without automatically copying account credentials. Protected playback remains subject to the platform's actual technical capabilities.

Observed requests are not proof of decoded content; a manifest is not a playable video by itself; a same-frame hint is not exact source identity. Restricted or inaccessible content is not reconstructed. No credential export. Separate ordinary browser playback, candidate eligibility and receiver success.

## Shared platform
Version 0.1.5 development preview, common compatibility contracts, original AIO signature, Zacte monochrome identity with restrained functional green (see [permanent design charter](../DESIGN.md)) and localization from inception. Preserve installed app identity and pairing protocol until separately validated migration. Do not introduce parallel consumer browser engines. Keep benchmark and test fixtures distinct from production features. Do not market experimental features as released.

## Delivery
One public repository and website. Every public downloadable binary has a published release, checksums, source provenance and clearly labeled platform/ABI. CI artifacts are developer diagnostics, not public downloads. Native device, emulator and controlled fixture evidence remain distinct. See [quality gates](QUALITY-GATES.md) and [distribution](DISTRIBUTION.md).

AIO — human engineering, AI-assisted development, open source.


## Core product first (owner decision 2027-01-01)
See [core scope and distribution decision](CORE-PRODUCT-FIRST.md). Local Connect and base applications take precedence; VPN and commercial hardware are deferred, with the laboratory branch preserved. No weakening of AGPL, corresponding-source, graphical or distribution gates.
