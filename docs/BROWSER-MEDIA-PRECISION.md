# Media evidence precision — 0.1.4

The preceding CI run 52403295674 compiled 118,377,771-byte ARM64 and passed Java/JavaScript unit gates; device smoke is a separate result. The TV-HLS retry remains independent.

This change closes false-positive cases: HTTP errors, network failure and successful non-media reclassification invalidate the entire known redirect alias group within the same frame; decoded/progress must both be true. Top-level direct media documents have exact-URL evidence distinct from embedded content. Neither the URL nor any credentials are sent in diagnostic messages. Tests cover alias invalidation, HTML decoys, missing progression, top-frame scope, navigation reset and existing cross-tab privacy. A user can explicitly copy the already-visible current HTTPS address into the manual handoff dialog, with no extraction of embedded sources. This does not assert that the address is a media stream; the receiver must confirm playback. No new auto-transfer feature, no universal detection claim.

Remaining: validate new native build, receiver hardware, adaptive source classification on authorized media, and physical UX.