# Owner acceptance register — Zacte 0.1.5

2027-01-01. This register complements DESIGN.md, the engineering ledger and the preservation baseline. Owner feedback is a set of independent obligations, not a request to choose a convenient subset. Do not close an item merely because code exists or CI is green.

## Owner requests and evidence

| ID | Requirement (preserve intent) | Observable acceptance | Implementation / evidence | State |
|---|---|---|---|---|
| UX-OWN-01 | Every request retained; no silent reduction or feature loss | Map each request to code, evidence, open issue; record intentional moves and omissions | This register; AGENTS.md | Process recorded; continuous |
| UX-OWN-02 | List/grid icons express their actual destination, not MultiView | Grid/list toggles show respective recognizable glyphs and work in library and appearance; labels agree | web/app.js, pulse_browser.py; 651735e | Implemented, new CI pending |
| UX-OWN-03 | Radio/media sound on/off means audible media, not UI effects or radio source | Speaker/mute glyph and accessible action reflect actual media mute, native media controls, external command and selected MultiView pane; check real radio stream, switching and zero volume | web/app.js, front_browser.py; 651735e | Web implementation; actual radio and native verification open |
| UX-OWN-04 | UI sound effects optional, discreet, consistent; remember preference | Toggle survives reload, no sound when off, no interruption to program audio, distinguish navigation/confirmation/zap/errors/connection, no rapid stacking | web/app.js; 651735e | Toggle and short cues implemented; full event mapping and human listening review open |
| UX-OWN-05 | Startup logo: original two-hook geometry, short quality animation and original sonic signature | On enabled sound, hear synchronized short cue when platform permits; muted by default; no delayed unwanted cue or fake loading; reduced motion; replay works even after completed animation | site/front.js, web/app.js, brand/startup.svg; 4a99f19 | Web cue implemented; startup policy, replay, synchronization, native sound and listening acceptance open |
| UX-OWN-06 | Light, precise Web Player; fine strokes, spacing, optical sizes, separators, typography, contrast | Review every visible control in all three themes at identical screen sizes and input modes; preserve focus, minimum targets and original media colors | web/style.css; 651735e, DESIGN.md | First optical pass; complete component-by-component visual audit open |
| UX-OWN-07 | Menus, dropdowns, dialogs, lists, buttons, hover, pressed, focus, disabled, empty/error/loading states crafted for modern Web | Keyboard, pointer, touch, RTL, long strings, zoom and reduced motion; no native-looking public selectors; no inconsistent radii or heavy stacked borders | site/front.css, front.js, front_browser.py; bbda9ad | Previous public menus CI passed; comprehensive Player review open |
| WEB-OWN-01 | Landing is first product impression; rich substance, concise visual storytelling, not a script description | Visitor understands why Zacte exists before feature enumeration; visual evidence of differentiators; human editorial acceptance | site/index.html, front.css; 4a99f19 | New narrative implemented; owner acceptance open |
| WEB-OWN-02 | User sovereignty: personal entertainment, time, attention, devices, media and data | Explicit ability to choose, discover, zap, pause, stop, leave, organize, save/restore, pair/revoke; do not oppose useful scrolling or claim universal protection | Four SVG acts and translated copy; 4a99f19 | New narrative implemented; review accuracy and completeness |
| WEB-OWN-03 | Show connected Browser, Player, Remote, Connect and their distinct roles | Story demonstrates find on one screen, play on compatible screen, remote control, consent and local communication; separate verified features from objectives | site/index.html; real test captures; 4a99f19 | Implemented narrative; native/Web interoperability limits remain |
| WEB-OWN-04 | Convey personal library and rich media uses, not only video | TV, radio, films, podcasts, favorites, authorized user sources, MultiView, guide, zapping, personal backup; explain continuity/recovery as engineering work until verified | site/index.html, demo.html | Partial: further showcase of real workflows and recovery evidence open |
| WEB-OWN-05 | Original animated SVGs, meaningful scroll-driven change, not gratuitous motion | Four conceptual scenes activate on natural forward/backward scrolling and can be selected; readable on mobile, static/reduced-motion fallback; no scroll capture | site/index.html, front.js/css, front_browser.py; 4a99f19 | Implemented; CI and visual acceptance open |
| WEB-OWN-06 | AIO (not IO): discreet signature only, About modal with elegant motion; human directs, AI assists, open source foundation | No AIO section in main content; exact four-path SVG; modal opens/closes with focus restored; no oversized footer; translated explanation | site/index.html, demo.html, front.js/css; 4a99f19 | Implemented; new CI pending |
| WEB-OWN-07 | International opening of landing, not just three languages | Complete 12-locale current keys, language names in original scripts, RTL Arabic, independent preference; no extra Player translation obligation | site/front-locales.js, front.js; 72 keys checked, no missing keys | Static check done; native editorial review and new responsive tests open |
| WEB-OWN-08 | Real demo demonstrates actual capabilities, not decorative videos or public IPTV catalog | Full Player sample mode first; separate personal library and connection guide; no default external source lists; original neutral sample media; playable controls | site/demo.html, web/app.js, front_browser.py | Previous tested; current regression run pending |
| WEB-OWN-09 | Monochrome elegant identity, original SVGs, no old green branding | Inspect rendered landing, demo and Player in each theme; no green surfaces in presentation, original media unchanged; no copied assets | DESIGN.md; site/front.css, web/style.css | Revisions present; full optical review open |
| REL-OWN-01 | Actual public delivery, not just commits | Exact deployed revision, live browser tests, screenshots, artifact identity, public access; no claim until verified | main deployment workflow | Previous bbda9ad published; 4a99f19 pending |
| REL-OWN-02 | Full product preservation and tested quality across platforms | Prior regression suite unchanged in intent, physical device evidence separated, no version bump | docs/QUALITY-GATES.md, quality/ux-preservation-015.json | Physical acceptance remains open |

## Review procedure (mandatory before claiming visual completion)

1. Inventory actual controls, including icon-only and dynamic-state controls. For each, record semantic action, active/inactive glyph, localized label, focus and disabled treatment, target size and actual event.
2. Compare rendered before/after screens with same content, device, viewport, theme and language. Inspect whole screen and detail at native scale; no approval by source inspection alone. Record defects individually, not a global subjective score.
3. Audit rail, top bar, mobile More, library toolbar, search, filters, list/grid, channel rows, guide, favorites, podcast/radio stage, playback overlay, media mute, fullscreen, MultiView, drawers, settings, pairing/QR, dialogs, source input, errors, first launch and empty state. Keep browser/remote/native player review distinct from Web.
4. Audit landing header, language/theme sheets, hero, mark, icon geometry, scroll story, captures, demo transitions, CTA, footer and About modal. Test touch, keyboard, screen reader, 200% zoom, RTL and long labels; reduced motion; modest device performance. Review visual details at 320, 390, 768, 1024 and 1440 CSS px.
5. Verify audio with actual listening and device/browser policy. No copied Netflix/Canal+/TF1 cues; original sound only. Keep media audio and interface sounds independent.
6. Record failed and skipped tests; report exactly which fixes remain open. Require owner visual acceptance before calling a design finished. Aesthetic review cannot be replaced with a green pipeline. Do not claim a complete audit when only targeted controls have been assessed.

References (internal engineering): https://www.w3.org/TR/WCAG22/ ; https://www.w3.org/WAI/ARIA/apg/patterns/dialog-modal/ ; https://developer.mozilla.org/en-US/docs/Web/Media/Guides/Autoplay ; https://developer.apple.com/design/human-interface-guidelines/ ; https://m3.material.io/ .

## Revision evidence

Previous public revision `bbda9ad080a63e6381ec58f5bb37ca01987c0f2a`: general 12/12 jobs and deployment passed. User rejects the aesthetic quality. This is not owner acceptance.

Current code revision `4a99f1924f8820e1bde8784b2442f4e7725e35df`: targeted icon/visual fixes (parent 651735e), four-act landing, discreet AIO, brand cue. Static landing locale coverage checked. New [Web run](https://github.com/sdev-ch/zacte/actions/runs/53054496649), [general run](https://github.com/sdev-ch/zacte/actions/runs/53054496680), [public promotion](https://github.com/sdev-ch/zacte/actions/runs/53054657614) still running when this register was created. Do not infer pass or publication.

## 2027-01-01 — touch and deeper interaction requirements

| ID | Requirement | Observable acceptance | State |
|---|---|---|---|
| UX-OWN-08 | Real touch feedback on both landing and Player; no touch hijacking | Sheet follows finger, short gesture springs back, valid gesture dismisses, pointer cancel clears, explicit close and ordinary list scrolling remain. TV focus unchanged. | Implemented in web/interaction.js; CDP mobile tests added, physical phones open |
| UX-OWN-09 | Refined small Player controls, not just general CSS | Channel category custom HTML5 details with visible choice, canonical check/chevron, 44px targets and 56px TV, escape closes filter only, selected channel styling, thin separators | Implemented in web/app.js/css; targeted tests, remaining component audit open |
| WEB-OWN-10 | Continuous storytelling, not only four static drawings | Real scroll changes current chapter and continuous SVG trace/progress; mobile swipe on illustration only, forward/back selection, ordinary vertical pan and pinch zoom; reduced motion respected | Implemented in front.js/css, front_browser.py; no visual approval yet |
| WEB-OWN-11 | Modern HTML5, SVG and JS serve the experience; sophisticated inside, simple outside | Native dialog/details/progress, Pointer Events, Web Animations only on cancellation, frame-coalesced scroll, no external library or continuous JS loop when idle | Targeted implementation; actual performance/accessibility measurements open |

## Latest owner correction — 2027-01-01
- UX-OWN-05 amended: sound only at Player startup, no sound button beside landing Z. Original ~0.6s motif, separate optional startup preference enabled by default (interface effects remain off by default). Browser playback policies apply; no delayed sound after denied autoplay. First deliberate media opening can play once if arrival blocked. Native launch sound and human listening review still open.
- UX-OWN-03/06: mobile radio gets dedicated real media controls, media mute/zero volume accurately represented, distinct radio/podcast/local media icons, mobile toolbar and navigation layout refined; podcast seek retained. Test with locally synthesized audio; physical radio and TV review remain open.
- WEB-OWN-10: preserve four story acts, extend to a visual invitation to the culture of choice, not a mandatory membership, animate product and control sections and discreet AIO paths. All 12 landing languages retained. More depth and actual visual acceptance still open.
- REL-OWN-01: 27f9174 promotion blocked by pulse touch reopen failure after successful drag; suppress trailing compatibility click after committed gesture and guard stale close handling. New tests required before publication.

## Attention sovereignty and personal audio — 2027-01-01
- WEB-OWN-12: reduce digital overload, visual distraction and technostress from continuous notifications. User chooses when to be informed or entertained. No unsolicited new-content alerts, push permission prompts, background update polling or engagement badges. Manual consultation by default. Necessary security, pairing and playback messages and explicitly requested reminders remain. No clinical claims: https://pubmed.ncbi.nlm.nih.gov/26121498/ and https://pubmed.ncbi.nlm.nih.gov/37280752/ ; benefits of disabling all notifications are not uniform. Explain through a distinct animated SVG chapter in 12 languages.
- AUDIO-OWN-01: make Podcasts directly visible in Web mobile navigation. Personal direct episodes, manual public RSS browsing and selected imports, saved feed references, resume/replay and backup. No catalog or algorithmic suggestions imposed. YouTube/Spotify references distinct from direct playback; official embeds need separate validation. Personal/family universe is the design direction; Kids/Junior future only. This requirement remains open until tested and published.
- REL-OWN-01: b180969 still failed More reopening in pulse_browser.py; deployment 53057942647 failed. Keep real touch regression; do not claim public radio or podcast changes before promotion.

## Owner-approved founding principle — 2027-01-01

> Zacte ne cherche pas à maximiser le temps passé sur ses applications, mais à maximiser la valeur du temps que l’utilisateur choisit d’y consacrer.

WEB-OWN-13: Preserve the approved notification-to-chosen-time SVG scene and narrative landing. Research belongs in dedicated GitHub documentation, not a bibliography in the landing. See [evidence](research/ATTENTION.md), [French notes](research/ATTENTION.fr.md), and [evaluation](research/EVALUATION.md). Do not treat time spent as an engagement optimization target. Documentation added; empirical product evaluation remains open.

- REL-OWN-01 (01 Jan): reproduced browser-level missing click after a completed touch drag locally. Scoped touchstart cancellation on noninteractive dismiss handles only, retaining exact immediate-reopen acceptance test. Minimal reproduction passed after fix; full application gates not yet confirmed. Public site remains previous revision until validated promotion.

- UX-OWN-03 / REL-OWN-01: touch regression fixed and Pulse passed at 197de63. New actual radio playback test reached pause and exposed asynchronous icon feedback. Immediate synchronization plus media event reconciliation implemented; added resume/external pause/zero volume tests. Public promotion still gated. Podcast rows show programme title. No change to approved landing story.

- REL-OWN-01: e610043 public Web deployment 53063028386 succeeded, with live mobile Podcasts and actual player checks. AUDIO-OWN-01: library-first ordering and local search refinement added; no external search or suggestions. Full regression required before promoting follow-up. Preserve approved storytelling and no-notification philosophy.


## Owner rejection — editorial quality, 2027-01-01
- WEB-OWN-14: owner explicitly rejects inappropriate icons, unattractive runtime screenshots and insufficient visible SVG storytelling. Previous CI or deployment is not aesthetic acceptance. Replace diagnostic screenshots in the opening with an original monochrome concept SVG; retain unaltered real evidence behind an explicit disclosure. Use the canonical reciprocal Connect glyph and library glyph in product overview; keep approved Zacte geometry and discreet AIO symbol. No new brand palette.
- WEB-OWN-15: require observable transformation during normal forward/backward scrolling: feed fades/moves, selected media emerges, connection rings change and control visual resolves. Preserve four chapters, native scroll, touch, reduced motion, twelve locales, calm notification scene, and existing demo/Player links. Opening illustration is a concept, not a claim of native device functionality.
- Evidence: landing HTML dccdb92, stylesheet 9002283, scroll logic 2aa443d. Targeted browser assertions added in b2d53bf; not executed in this review. Visual design review, screenshots of the rendered revision, physical mobile checks and publication are still open. Do not promote solely from source inspection; keep the owner rejection open.


## Web finishing pass — owner feedback 2027-01-01
- WEB-OWN-16: replace static-looking landscape hero with time/attention prologue; real reversible scroll-controlled SVG positions and clock-to-brand transition. Place illustration between introduction and calls to action on mobile. Preserve continuous chapter film and other accepted scenes. English/French/Arabic editorial condensation; other locale strings preserved for this pass. Demo first card becomes editorial vector, links and sample playback unchanged.
- UX-OWN-10: correct music/radio alias (canonical distinct note), remove redundant topbar settings on Web Home while preserving navigation and sources action, use plus for source addition on mobile. Preserve bottom navigation.
- UX-OWN-11: inline animated original two-hook startup mark, visible on Web first render for a bounded 740 ms after render, no network dependency; reduced-motion and native readiness preserved. This deliberate small visual dwell follows owner request; no fake progress. Test and inspect public Web before acceptance.


## Evidence-led opening — 2027-01-01
- WEB-OWN-17: show three short real Web Player recordings before the narrative: direct channel, radio, chosen video, then add to favorites and retrieve it. Use isolated original local test media, explicit silence/fixture labels, user-initiated playback only. Generate screen recordings and posters in browser acceptance; stage exact artifacts and verify playback; do not simulate UI or imply live stations. Mobile Web and wide Web evidence is not physical Android TV evidence.
- REL-OWN-03: e6d22c3 publicly deployed in run 53069228058; all 12 general jobs and independent Web validation passed (53069176675 / 53069176682). This does not certify full library sync or Windows Gecko Browser. Existing remote catalog/paired control is not bidirectional library replication. Keep the public cross-device continuity objective and Windows Browser unavailable/planned notices until implementation and independently reproducible tests prove otherwise. New 3-film revision requires fresh gates.


## Art direction and narrative audit — 2027-01-01
- Inspected real CI screenshots at 1440 EN and 390 FR (artifact 18375588292 from failed run 53076177756). Observed: orphan punctuation in English hero, repeated universe/choice headings, mobile three large media surfaces creating a long pause before the narrative, and unpopulated posters in initial screenshot (recordings generated later). Desktop story whitespace is intentional sticky-stage space but excessive; full-page screenshot does not show animation. No new aesthetic acceptance claimed.
- WEB-OWN-18: tighten hero measure/size, balance headlines, compress scroll chapter distances while preserving reversible visual stages and touch, shorten chapter headings and clarify functions versus commitments in all 12 locales. Include approved exact French founding principle in culture and translations elsewhere. Keep no autoplay or infinite animations. On mobile, explicit 3-choice controls show a single real video; desktop retains all three. No added engagement prompts. Verify narrow selection and posters in final screenshots.
- REL-OWN-04: 4f965d0 failed in both Web gates: recording test looked for native-only .mobile-destination on responsive Web. Use actual Web navigation on both viewports; keep playback and favorites persistence assertions; do not mislabel mobile Web as Android native. Re-capture after recordings are produced. Previous successful public revision e6d22c3 remains until new validation passes.


## Brand and choice contract — 2027-01-01
GO ZACTE. retains the final E in every language; French Zactez-le. Short definition accepted. Public identity must not contain retired branding; historical downloads, persisted identifiers, app IDs and protocol compatibility require migration testing rather than blind replacement. New Web Player users have explicit opt-in sound controls, equal all/none/save, locally persisted; existing settings preserved. Browser optional blocker onboarding and native first-install controls remain open implementation gates; no universal filtering, synchronized library or unavailable Windows Browser claim. Trademark clearance remains open. Only original/authorized media in official demos.


## Publication repair — 2027-01-01
- Latest brand run 53079061418 failed on obsolete English definition assertion. Replace with exact approved English wording, verify exact French definition and signature in every locale; update independent public live gate too.
- Earlier art-direction run 53077286021 passed Web tests, and 53077286057 suite passed, but public stage 53077315337 failed because final suite staging had no ZAP_OUT and omitted the three generated WebM recordings. Use exact same-run RUNNER_TEMP capture fallback and test actual staging output against recorded bytes, including the separate CI-step environment. Never publish absent media. Keep existing public revision until new checks pass.
- Canonical temporary site: https://sdev-ch.github.io/zacte/ . No custom domain deployment or DNS change.
