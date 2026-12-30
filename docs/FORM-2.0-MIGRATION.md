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

## Strict preservation and Browser build repair
Run 52749678811 succeeded for suite, Windows Player, Remote, Android Player phone/TV and receiver but Browser Java compilation failed: FormGlyph's AndroidX PathParser was not on the compile classpath and FormFields was omitted from the explicit shared-source sync. Declare AndroidX Core directly and include FormFields without removing any graphical component. Pin existing icon IDs/variants and eight settings paths from the pre-fix revision, enforce them in CI and add UX-12 (P0). Capture the actual simulated TV picker in all three themes under the same conditions and assemble a side-by-side image; physical evidence and before/after coverage on all editions remain open. No test success claimed for this repair before the next CI run.

## Settings preservation follow-up
Keep all eight settings paths visible, including a truthful unavailable state for Connect when neither local transport is available. Use the existing reciprocal Form Connect icon instead of a TV glyph; remove the obsolete Chrome pairing instruction from this active UI without removing the native pairing action. Restore focus to the exact theme choice after rerender, expose pressed state, preserve layout for long labels and RTL, and distinguish focus from selection. Add simulated TV and mobile assertions for stable paths, icon identity, theme selection and focus. Physical and optical evidence remains open; no changes to approved SVG geometry or protocol.

## Navigation icon refinement — library 2.0.1
Refine 20 existing navigation/utility drawings, add 20 small variants, preserve the prior exact symbols in a reference JSON and compare at 16/36px side by side across the three Form themes. Canonical inventory: 96 V2, 162 legacy, 258 base IDs unchanged. Updated Web generated map and catalogs, and structural CI inventory checks. Native adoption and optical/physical acceptance remain open. No logo or product version changes.

## Navigation icon refinement — library 2.0.2
Refine the remaining 26 navigation symbols with stable IDs and small variants. Preserve exact previous artwork and compare all three themes at 16/36px. The catalog now has 122 Form V2 and 136 legacy references, including all 60 navigation symbols in V2. Appearance choices retain swatches and add semantic icons; list/grid action uses the corresponding existing Form symbol. Native adoption, real optical validation and CI remain open. Product version remains 0.1.5.

## Player icon refinement — library 2.0.3
Refine the 34 remaining Player outlines, preserve all base IDs, previous artwork, filled variants and existing controls. The three catalogs and generated Web map now contain 156 V2 candidates and 102 legacy references. All 54 Player and all 60 navigation base IDs have candidates. Use the dedicated channel list and refresh glyphs on existing drawer, channel picker and retry actions. No feature is implied by icon availability; native adoption and optical/device acceptance remain open. Product version 0.1.5 unchanged.

## Browser icon refinement — library 2.0.4
Refine 26 remaining Browser outlines and add small variants; retain exact prior paths and three-theme comparisons. All 35 Browser, 54 Player and 60 navigation base IDs now have V2 candidates. Shared native FormGlyph adds globe, refresh, history and info; ChromeIcon uses these and the existing forward glyph while retaining all fallback drawings and commands. Shield feedback, media detection, consent, transport and platform features unchanged. No physical or optical acceptance implied. Canonical count: 182 V2 / 76 legacy. Product remains 0.1.5.
