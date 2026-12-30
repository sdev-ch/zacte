# Form 2.0 migration — 0.1.5
Source of truth: DESIGN.md and design/tokens/colors.json; owner direction 30 Dec 2026. No change to approved Z/AIO geometry or media/security protocols. This commit replaces the landing stylesheet, uses Form catalog drawings in the explanation and Player controls, recolors existing launcher shapes, generates Windows icons at build time and adds contrast gates. Dark default, explicit Light and Intermediate. No content desaturation. Native overlay/Remote/Browser theme and icon integration, remaining legacy symbol review, real screenshots, device optical acceptance and Windows Browser remain open. Do not claim the full design migration is certified. Preview assets published before this revision retain their original design; only publish rebuilt assets after same-revision validation.

## Native pass
Added shared semantic FormColors and a native renderer of exact Form paths for supported controls. Browser has default Dark and explicit Intermediate/Light; Remote has three stored choices and retains native pairing storage. Native playback remains black, including the startup mark (original launcher asset). Older glyphs not yet refined remain compatibility assets; physical, optical and three-theme acceptance is still open.

## Form catalog and semantic shield
The staged site exposes the official catalog SVGs and source sprite. The shared Player consumes all approved V2 symbols via a generated checked map, keeping explicitly legacy controls only where no approved counterpart exists. The real launcher asset replaces the old hardcoded Z in the Player rail and splash. Owner-approved red is limited to the Browser shield for positive block events; colors are theme-specific semantic tokens. Functional green is reserved for explicit active selections, not decoration. Device visual acceptance remains open.

## Finite experience and expressive story
The shared Player showcase now presents a finite four-item selection with localized, unobtrusive captions over the existing original clips. Playback no longer loops automatically, including MultiView; explicit replay and close are offered when the single selected clip ends. The landing has a three-step interactive narrative (choose, enjoy, stop) that advances only when the visitor chooses. It illustrates intent, not measured health outcomes. Existing six-second media are reused; new rendered video content and physical verification remain open.

## Download consistency and mobile entry
An installed Player links to the canonical public catalogue rather than maintaining a duplicate green-era download page. The Form landing resolver verifies exact build commit, public prerelease and every required asset before enabling matching downloads. Previous releases are not relabeled Form 2.0. The mobile demo shares the finite narrative and offers direct playback. The final public site still needs successful deployment and independent HTTP verification.

## Micro-surface pass
Corrects inherited Browser dialog tints (including intermediate text), shared Connect picker labels and surfaces, desktop startup background, Help Center palette and retired extension links, and Player Web menu/drawer/field/focus/notification and playback contrast. UX-11 records remaining screen-by-screen acceptance. Physical captures, native platform menus, remaining legacy icons and full runtime validation are still open. No version or protocol changes.

## Native micro-details — follow-up
Native editable fields now use semantic text, hint, selection and focused/unfocused control colors; DNS checkbox has a semantic checked tint. Remote settings, pairing-related dialogs, channel-library menu icon and credits use the selected Form theme. Player search and native dialog border retain playback-dark contrast. Existing About callers using the playback-dark overload remain unchanged. These are source changes, not proof of device acceptance.
