# Cast Library — Player, Browser and intelligent Remote
2026-12-31. Draft implementation contract; no functional screen yet. Use Form 2.0 and all three themes, preserve existing navigation and icons. No hidden loss of controls. See PRIVATE-REPLICATION.md.

## Player — television, desktop, mobile, web
A first-class Casts entry adjacent to existing TV/radio/media. Open own named lists, select list and item, play, next/previous/last with existing remote affordances. Show list name, position, compact actual receiver status and source availability. Rename/reorder/favorite/delete accessible via an explicit More action, not forced during viewing. Use list drawer separate from video and retain existing playback, AIO mark and multiview. TV D-pad and Back return predictable focus; stable item IDs and current revision prevent stale edits. Existing TV remote can do essential actions without phone; phone is optional. No autoplay, no imposed categories or recommendations. Empty state invites adding a Cast, no demo sources in private collection.

## Browser
At confirmed eligible resource: Play now / Add to Casts / Add and play. Choose paired receiver or authorized synchronized library, choose existing list or create; batch selection explicit, source eligibility checked on save. Adding alone never interrupts current playback. Do not expose session credentials, bypass DRM, or auto-save browsing activity. Sender confirmation is not playback proof; receiver status authentic.

## Remote — smartphone as editor
Keep primary D-pad, volume, playback, zap and current target visible. A Casts button opens a compact bottom sheet on mobile (accessible full-screen fallback when keyboard is open), list selector, current item, finite ordered list, search, next/previous/last. Tap item to select/play only with clear action. Overflow per list/item: Rename, Move, Reorder, Favorite, Remove, Send a copy. Editing uses native phone keyboard, text input length limit, cancel/save, keyboard-aware layout, focus restore. Reorder via drag plus accessible move-up/down controls; no gesture-only commands. Show confirmation for delete, sharing, replace and scope changes. No hidden automatic replay when disconnected. Show pending until authenticated persisted acknowledgment; reject stale revision or show conflict and refresh, keep draft. No raw URL by default in Remote projection. Independent grants for viewing/editing/sharing; revocation and target change close old sheet and cancel stale actions. Same existing Connect pairing; no repeated QR for ordinary authorized actions. No new account. UI should not display diagnostics by default.

## New device and privacy
On Player first launch: pair with an existing trusted device, explicitly select join private library or import copy/backup. Automatically synchronize authorized scope afterwards, local usable while offline. User can exclude a list or device. Separate current TV playback state from shared collection state. No one else sees lists automatically. For private exchange: recipient sees selected list preview and can refuse; creates independent copy unless separately invited to shared scope. Backups encrypted, not automatic public cloud. No public feed.
 
## Release gates
Verify all 4 Player editions, all relevant Browser editions, Remote phone and standard TV D-pad. Record baseline/proposed screens at comparable viewport, locale and input, 3 themes, long labels, RTL, keyboard, font scaling, 48dp touch targets. Test edit/ack latency, stale messages, simultaneous offline edits, deletion/restore, private transfer, no unauthorized reads/writes, source expiry, loss of network and restart. No production UI claim until evidence exists.

## Setup once
First launch offers Join my universe, Import backup or local setup. Once authenticated and enrolled, retrieve authorized lists and preferences without repeated manual entry. Preview conflicts before merging existing local setup. Phone remains optional. See [onboarding](UNIVERSE-ONBOARDING.md).

## TV approval and sync status
Default Browser/Remote flow: TV approves scoped access, then exact batch changes. Show add/update/duplicate/conflict/removal/result counts and last verified sync/backup separately; failure/refusal does not refresh success. Preserve draft, existing list and playback. See [sync protocol](SYNC-PROTOCOL.md).
