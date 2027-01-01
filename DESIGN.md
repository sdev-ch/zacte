<!-- SPDX-License-Identifier: GPL-3.0-or-later -->
# Zacte Design System — permanent visual and interaction charter

**Design revision 2.0 — Form | Owner direction: 30 December 2026 | Product milestone: 0.1.5 (not a release certification).**

This is the normative design reference for Zacte. It supersedes Mineral Jade, earlier green-first branding and conflicting visual instructions. Read it before any UI, marketing, icon, chart or visual asset change. The approved direction is the Zacte monochrome design system with a restrained functional green. Familiar interaction, accessibility, optical balance and craftsmanship are its core principles. The exact tokens and sizes below are canonical Zacte project decisions. Changes to identity, approved logo geometry, semantic colors or cross-platform design rules require explicit owner approval. Extend components without redesigning the system.

## 1. Scope and product principles

All Zacte-owned interfaces: Player (Windows Desktop, Android TV, Android Mobile/tablet, Web including macOS/Linux without installation), Browser (Windows Desktop, Android TV, Android Mobile; Gecko-only target), Remote, Connect integrated across native and Web where supported, Signal, website, installers, onboarding, errors, settings, documentation, charts, packaging and future hardware. This is a design target, not proof that each edition is shipped. Keep existing functionality, installed application identity, pairing and media-engine contracts intact.

Zacte = Zap And Control Time & Entertainment. Official name: Zacte. Slogans: THE END OF ENDLESS. / THE RIGHT TO ZAP. The user chooses, watches/listens, zaps, filters, pauses, stops and leaves. No product-added advertising, forced infinite feed, manipulative engagement or autoplay designed to retain attention. Prefer familiar interactions and explicit, reversible control. Content supplies visual richness; the shell stays calm.

## 2. Canonical colors and themes

Machine-readable source: [design/tokens/colors.json](design/tokens/colors.json). All owned UI colors must resolve to semantic tokens from this file. Use sRGB. No independent platform palettes, hard-coded component HEX, reintroduction of jade, blue brand accent, gradients or ambient tinted surfaces. Black/white/gray dominate. Subtle neutral opacity is allowed when composited contrast is verified.

| Role | Dark | Intermediate | Light |
|---|---|---|---|
| Background | #000000 | #E5E5EA | #FFFFFF |
| Surface | #1C1C1E | #F5F5F7 | #F5F5F7 |
| Raised | #2C2C2E | #FFFFFF | #FFFFFF |
| Secondary surface | #3A3A3C | #D1D1D6 | #F2F2F7 |
| Primary text | #FFFFFF | #1D1D1F | #1D1D1F |
| Secondary text | #AEAEB2 | #48484A | #636366 |
| Primary action / ink | #FFFFFF / #000000 | #000000 / #FFFFFF | #000000 / #FFFFFF |
| Decorative separator | #3A3A3C | #C7C7CC | #D1D1D6 |
| Necessary control border | #8E8E93 | #636366 | #636366 |
| Hover | #3A3A3C | #D1D1D6 | #E5E5EA |
| Pressed | #48484A | #C7C7CC | #D1D1D6 |
| Focus / contrasting outline | #FFFFFF / #000000 | #000000 / #FFFFFF | #000000 / #FFFFFF |
| Functional green fill | #30D158 | #34C759 | #34C759 |
| Green text on base surfaces | #30D158 | #11632D | #11632D |
| Text on green fill | #000000 | #000000 | #000000 |

Additional palette grays: #8E8E93, #AEAEB2, #C7C7CC, #D1D1D6, #636366, #48484A and those in the table. See JSON for the exhaustive allowlist.

Green is the sole optional branded functional accent; use a natural system-green family, not mineral jade. Use it for a verified connected device, confirmed playback/selection, successful completion, a checked toggle or a small meaningful action that would otherwise use blue. Do not color all buttons, backgrounds, cards, titles, logos, navigation or entire layouts green. Normal primary actions remain black/white. Aim for only a few small accents per view, no decorative green. Green fills on light surfaces need a contrasting boundary or mark when essential; use dark green for readable text, not bright green. Focus must be distinct from selection, connected from playing, and pending from success; use text and shapes as well as color. Error and warning default to monochrome with explicit icons and labels. Owner-approved exception: the Browser shield briefly uses the semantic blockEvent red only after an actual positive blocking or hiding event. Neutral shield returns automatically; no red background, no decorative red, no false alarm for a zero count. Green remains reserved for meaningful verified states. Honor OS accessibility/forced-colors and native security/system UI even when colored. Third-party logos, channel marks, flags, photographs, videos, websites, and media thumbnails retain original colors. Never globally desaturate or invert content.

Support dark, intermediate and light; system preference where available, explicit override persisted independently of language. TV defaults to dark unless overridden; playback canvas remains black. No arbitrary automatic recoloring. All combinations, including translucency and over-content overlays, require measured contrast.

## 3. Brand assets

Use the existing owner-approved Zacte vector as the only geometry source: flat two-linked-stroke Z, original proportions, joints, rounded tile and optical margins. Do not trace screenshots, regenerate it with AI, redraw curves, or imitate third-party marks. Recolor only: black on white or white on black, transparent monochrome when legible. Preserve SVG viewBox and aspect ratio, provide optical safe space (target 20% of mark height outside the lockup), platform-specific adaptive icon masks, and test at 16, 24, 32, 48, 96, 192 and store sizes. Use contrast-safe tile boundaries when needed. No text in launcher glyphs. Wordmark Zacte is never stretched; no unapproved product renaming.

Retain original four-path AIO SVG, monochrome, modest visual prominence; in player use the AIO symbol alone linking to About. On website/docs use discreet AIO signature; no “By AIO”, IO or IEO. Never replace original paths. Preserve third-party attribution and licenses. Inspect existing source assets before migration; absence of approved source is a blocker, not permission to approximate.

## 4. Zacte Icons — original, consistent, familiar

Create a project-owned SVG family with original geometry for Zacte-specific functions and consistent universal controls. Use clarity, optical balance, simple silhouettes and familiar metaphors; do not copy proprietary third-party symbol paths, artwork, branded casting glyphs or product icons. Lucide or other reviewed permissive open-source icons may be starting material for universal actions, with license notices and consistent adaptation; keep a provenance register. Do not mix unrelated icon families or use emoji for product controls.

Construction: 24×24 viewBox, nominal 1.7-unit Form stroke (2 units at 16–20px), optically adjusted where needed; round caps/joins, optical padding ~2 units, aligned centers and baseline; pixel-fit small exports; no gratuitous fine detail. Filled variants only where meaningful (selected/playing), maintaining recognizable silhouette. Standard UI glyphs 20/24 logical units, key controls 24/32; TV sizes below. Use currentColor or equivalent semantic tint. All controls have accessible localized labels and appropriate state. Mirror only truly directional icons in RTL; transport timelines, media playback and logos follow their actual semantic direction. Provide light/dark/high-contrast versions through tokens, not duplicated artwork.

Required icon inventory (design concepts, not already delivered artwork):
| Group | Required symbols and meanings |
|---|---|
| Player | play/pause/stop, skip/next/previous, channel up/down (zap), live TV, radio, VOD, local files, playlist/M3U, guide/EPG, subtitles, audio track, volume/mute, quality, fullscreen, aspect ratio |
| Zacte-specific media | zap (one simple directional chevron per action with visible channel context), multiview 2 and 4 (distinct equal screen divisions), active audio pane (speaker + pane marker), favorite, recent, filter on/off, parental preference, sleep timer, return to live |
| Browser | address/search, tabs/count, new/close tab, back/forward/reload, history, bookmark, shield on/off, detected media (play inside observation frame), source candidate vs verified media (distinct outline/check), open in Player, compatible handoff |
| Connect | discover screens, pair/QR, paired, connecting, connected, disconnected, reconnect, revoke, choose receiver, reciprocal Connect (TV and mobile + two opposing arrows, compact curved chain), send media (screen + one-way transfer arrow), whole-screen cast (distinct screen outline), receiver-confirmed playback (screen + play/check), wrong/unavailable receiver |
| Remote | D-pad, OK, back/home, channel +/- and volume +/-, mute, playback keys, keypad, guide, choose screen, disconnect |
| Signal | audio waveform, video quality, buffering, latency, diagnostics, original/processed comparison, reset |
| General | settings, help, information, menu, close, add/remove, copy, search, download, external link, keyboard, accessibility, loading/error/warning/success |

No icon may imply that a detected source is playable, a request is a confirmed receiver session, or a shield guarantees complete blocking. Separate those states visibly. Preserve familiar playback and navigation metaphors. Design a restrained product differentiation: shared Zacte identity, optional original secondary glyphs for Player, Browser, Remote, Connect and Signal; no independent colored sub-brands or changes to official Z logo. New launcher marks require owner review. Maintain an icon catalog with stable IDs, meaning, 16/24/32 previews, outline/selected variants, RTL behavior, accessibility names and provenance.


### Canonical icon assets — mandatory

The [Zacte Icons library](design/icons/README.md) contains 258 stable base IDs, with current Form V2, legacy and small-size variant counts maintained in the canonical manifest, plus 4 compatible transport variants. The legacy drawings are not approved for new UI without review. [Visual catalog](design/icons/catalog.svg) · [SVG sprite](design/icons/zacte-icons.svg) · [Manifest and stable IDs](design/icons/manifest.json) · [Standalone SVG exporter](design/icons/export_icons.py). Read the catalog before creating any UI icon. Reuse canonical IDs; do not regenerate, redraw or import competing sets for existing functions. Extend the shared library only for genuinely new semantics; update manifest, sprite and visual catalog together. Reserved assets do not announce released functionality. This is reference artwork pending optical and device acceptance; review at actual sizes, in all themes and input modes before integration. The official Zacte and AIO logos remain separate, unmodified assets.


### Form 2.0 — owner-approved artistic direction

Use the Form family: optical balance, continuous curves, deliberate negative space, rounded independent media panes, simplified silhouettes, fewer internal marks. Standard size 24–40 logical units; 16–20 uses small variants when provided. A heavier stroke does not establish small-size acceptance; test actual rasterization and refine dense geometry individually. Filled play/stop and round-ended pause are intentional. Preserve familiar media conventions; no gratuitous square containers around every glyph. Zapping uses one chevron with visible Channel context; separate volume controls with clear labels. A bare chevron is not a unique channel metaphor. **Connect** is reciprocal: two screens plus two opposed arrows for the full glyph, curved chain links for compact `z-connect-small` and `z-connect-link`. One-way arrows are reserved for directional actions such as sending media, not connection. The official Zacte/AIO marks and monochrome palette remain unchanged. No public third-party design inspiration reference. The Form direction is approved, not every rendering; optical and device acceptance remains mandatory. Preserve legacy IDs, refine remaining assets individually rather than applying an automatic restyling.

## 5. Typography, layout and components

Use Inter (OFL, with required license notice) or platform-native accessible system fonts; use proprietary system fonts only through legally available native system APIs, never redistribute them without appropriate permission. Noto Sans Arabic or equivalent licensed font for Arabic. Weights 400 body, 500 controls, 600 section titles, 700 major headings. Avoid thin text. Web/desktop reference sizes: display 48–64, h1 32–40, h2 24–28, h3 18–20, body 16–17, secondary 14, metadata 12–13 CSS px; body line height 1.45–1.6. No essential information below readable size. Adapt to platform text scaling and use tabular digits for time, channel and diagnostics. FR/EN/AR, RTL, translation growth, logical alignment and language independent of theme.

Spacing scale (logical units): 4,8,12,16,20,24,32,40,48,64,80,96. Radius: 6 small, 10 controls, 16 cards, 20 large surfaces, 24 panels, half-height pills only where appropriate. Align to grids, avoid excessive cards/borders, preserve negative space and optical balance. Use neutral separators, one main action per context, plain-language labels. Secondary actions neutral, tertiary icon/text. Required states: default, hover where applicable, focus, selected, pressed, disabled, loading, empty, error, warning, success. Maintain correct roles and state announcements; no color-only indication. Motion 100–150 ms feedback, 150–220 ms transitions, up to 300 ms for major context changes; reduced-motion fallback. No glow, gratuitous blur/glass, parallax or engagement animation. Overlays use contrast-safe neutral scrims and opaque fallback.

## 6. Platform-specific UX contracts

| Dimension | TV (10-foot) | Mobile/tablet | Web/Desktop |
|---|---|---|---|
| Input | D-pad, remote, keyboard arrows | Touch, native back/gestures | Mouse, keyboard, touch when available |
| Navigation | Predictable focus groups, stable return | Bottom/top navigation as appropriate, adaptive tablet panes | Header/sidebar, tabs, shortcuts |
| Density | Few large items, large text | Moderate, reachable controls | Responsive, more information when space allows |
| Focus | Mandatory visible directional focus | Focus for external keyboard; touch feedback | Keyboard focus, hover distinct |
| Content | Immersive video, dark canvas | Portrait/landscape, safe insets | Resize, fullscreen, multiple panes |

**TV / Android TV:** Design at 1080p reference and adapt to 720p/4K via density-aware units. Start with 48dp safe horizontal / 27dp vertical at a 960×540dp reference, adjust for system insets/device; avoid edge clipping. Use approximately 20–24sp primary text, 16–18sp secondary text and 32sp headings, 24–32dp glyphs, 56dp+ key focusable targets; verify at real couch distance, not just screenshot. Visible 2–4dp contrast-safe focus outline (two-tone on photos), optional scale 1.03–1.05 without reflow/clipping, reduced-motion fallback. Focus order explicit, restore focus after back/modal, no focus traps, no reliance on swiping/touch/mouse. D-pad/OK/back fully operational including Browser tabs/address entry, Player EPG and multiview, receiver picker. Channel up/down zaps without opening a menu; quick info bar, accessible audio-pane selection, dismissible controls. Do not transplant mobile UI onto TV. Test remote-only on physical hardware and emulator separately.

**Mobile / tablets:** Android touch targets at least 48dp; aim for 44×44 CSS px on touch Web. Keep frequent controls reachable, respect system gestures and safe insets; support portrait/landscape and tablet adaptive list/detail. Use native keyboard, appropriate input type, back behavior, readable dialogs. Player overlays do not obscure subtitles; Remote is deliberately tactile: stable D-pad, grouped channel and volume controls, clear active receiver. Pairing requires explicit consent and reversible disconnect; distinguish request from acknowledgment. No accidental zapping through ambiguous swipes; gestures have visible alternatives.

**Desktop / Web:** Responsive marketing and player layouts, keyboard-first access, clear hover/focus, zoom and resize, meaningful browser history/back, native OS conventions. Test 320/375/768/1024/1280/1440/1920 CSS px; 200% zoom and reflow at 320 CSS px. No unintended horizontal overflow except intrinsically two-dimensional guides/tables/charts with accessible controls. Desktop Browser may expose tabs/sidebar, but TV has a dedicated focusable navigation model. Maintain Web Player parity with applicable native features; distinguish unavailable capabilities honestly. No fake buttons, no invented feature marketing. Website shares tokens and typography; product name, download availability and actual version must match evidence.

## 7. Product-specific component contracts

Player: personal TV/radio/VOD/local media, M3U/XMLTV guide, fast zap, thin transient information overlay, multiview 2/4 with visible audio owner, clear empty/error/retry states. Native aspect ratio, original content colors, captions unobscured. Browser: minimal chrome, understandable navigation, observable media vs verified playback vs transfer eligibility, clear optional user-controlled filters, no styling of external pages or favicon. Remote: explicit target screen, pairing/revocation, transport and channel controls, no false confirmation. Connect: separate media handoff from screen mirroring; connecting/paired/confirmed/error states, consent, receiver name and recovery. Signal: optional processing, original default, explain measurable changes, diagnostics accessible but not in the way of playback. No redesign may remove a function or alter a media/security contract.

## 8. Charts, tables, EPG and diagnostics

Use the same design tokens. A chart is information, not decoration. Choose line for time series (latency, bitrate, buffering), bar for comparisons, scatter for relationships, table for exact values. Label axes, units, timezone, period, source, sample count and missing data; distinguish measurements from estimates, current vs historical and original vs processed. Never fabricate values, interpolate gaps silently, use 3D, misleading scales, unexplained dual axes or smoothing that conceals anomalies. Bar baseline zero by default; document justified exceptions for other chart types. Use neutral gridlines, readable labels, direct labels where possible, green only for one focal series or meaningful selected/confirmed measurement. Distinguish multiple series using line dash, markers, stroke widths, labels or hatching; no red/green-only comparison. Verify 3:1 contrast for meaningful graphic boundaries and 4.5:1 for normal labels; avoid pale gray data marks. Provide text summary, accessible data table and keyboard/touch/D-pad inspectable data where relevant. TV diagnostics are simplified and large; desktop can expose detail; mobile uses responsive summaries and on-demand details. EPG: sticky channel/time headers, visible now marker, clear selected program and focus, no reliance on color, accessible scrolling; preserve original timezones and program metadata.

## 9. Engineering and governance

Canonical charter: this root DESIGN.md. Canonical color tokens: design/tokens/colors.json. Root AGENTS.md directs all human/AI contributors here. Use one semantic source and generate/adapt CSS variables, Android resources (including TV), desktop resources and Web components. Centralize future spacing, typography, radius, motion, icon mappings and platform density tokens under design/; do not invent independent values. Keep source SVGs, icon catalog and license/provenance ledger in shared design assets or existing canonical asset paths; reference rather than duplicate. Maintain a visual component catalog showing every state across themes and input modes. Do not change architecture or dependencies solely to imitate a third-party implementation. Respect existing license boundaries.

Every visual PR must cite this revision, identify affected surfaces, describe token/asset use and attach evidence. Changes to palette, logos, icon language or platform interaction fundamentals require owner sign-off and a recorded design decision (reason, impact, compatibility, before/after). No version bump without owner approval. Never reinterpret this charter based on a one-off prompt; if conflicting instructions arise, surface the conflict. Preserve existing UI until its replacement passes acceptance.

## 10. Acceptance and regression gates

Before declaring visual completion:
- Inventory existing colors/assets, preserve official SVG geometry with path-level comparison; migrate obsolete jade/blue brand values. Scan owned source and generated assets for non-token colors; documented exceptions for external/system content, flags and authorized accessibility modes.
- Verify WCAG 2.2 AA on Web: normal text ≥4.5:1, large text ≥3:1, necessary control/graphic information ≥3:1; visible unobscured keyboard focus; native equivalents on other platforms. Green fill on white needs contrasting mark/boundary if required. Verify actual composites, all states, disabled legibility as practicable, text scaling, reduced motion, screen readers and color-blind simulations.
- Snapshot each theme and platform at representative sizes; include default, empty, error, long labels, RTL, focus/selected/pressed and playback. Include original-color media fixtures. Verify no overflow, clipping, distorted logos, poor optical alignment or inaccessible icon-only controls.
- Test real remote-only TV navigation, mobile touch/back/rotation, keyboard-only Web/Desktop, pairing and receiver acknowledgment, zapping, EPG, multiview, Browser and filtering, and Signal diagnostics. Separate simulator/emulator, physical hardware and build evidence. Record exact commit, OS/device, dimensions, theme and result.
- Run functional regression gates in docs/QUALITY-GATES.md; no removed features, no false readiness claims. Review performance on modest devices, avoid expensive effects. Report failed, skipped and unavailable tests, not fabricated screenshots or measurements.
- Public releases and site only promote tested capabilities. Existing binaries are not certified by adoption of this document.

## 11. Authoritative references

- Android TV focus system: https://developer.android.com/design/ui/tv/guides/styles/focus-system
- Android accessibility: https://developer.android.com/guide/topics/ui/accessibility
- WCAG 2.2: https://www.w3.org/TR/WCAG22/
- Inter: https://github.com/rsms/inter ; Lucide: https://github.com/lucide-icons/lucide

**Permanent principle:** familiar, simple, accessible. The content brings color; the product brings control. Zacte remains its own identity. AIO — human engineering, AI-assisted development, open source.

## Form 2.0 — scenario-first polish
Use platform focus and playback patterns as ergonomic references, not copied artwork. The personal podcast collection is finite, user-selected, and separate from live radio; no automatic next episode. Show a meaningful position, explicit replay, and ordinary pause/seek. Keep media identity and progress through temporary network interruptions. Add acceptance for first launch, empty collection, failed source, resume, pause, explicit replay, TV remote navigation and reduced motion. Visual review must use compiled interfaces, not design mockups. References: https://developer.apple.com/design/human-interface-guidelines/designing-for-tvos/ and https://developer.android.com/design/ui/tv/guides/foundations/navigation-on-tv.

## Brand motion — two-hook assembly
Canonical geometry stays in `branding/icons.json`. The owner-approved Web Player arrival is the reference: white two-hook strokes on black, 10-unit round strokes, upper draw 620 ms, lower draw 620 ms with 55 ms offset, translations ±11/9 and opposing ±12° rotation, easing cubic-bezier(.2,.72,.2,1), Zacte wordmark fades in over 480 ms after 150 ms. Native Android Player, Browser and Remote reuse BrandStartup.java; Windows Player uses the same Web renderer. One bounded 740 ms visual arrival and 180 ms exit, no looping or artificial loading progress, no third-party request. Media actions take precedence; reduced motion skips decorative dwell, shared intents remain direct. Website logo replays the same two-stroke sequence within its existing layout. Test compiled products and early completion/interruption. See [engineering ledger](docs/ENGINEERING-0.1.5.md).

### Mobile navigation refinement
Keep primary navigation stable. Group secondary destinations by intent (watch/listen, collection, settings); use compact list rows rather than repeated framed buttons. Preserve explicit close, swipe dismissal, current destination semantics and focus restoration. Mobile home exposes podcasts beside radio without removing any existing destination. For TV use a separate remote-first focus review. Do not claim visual completion before real screenshots and usability checks.

## Owner-approved content contrast — 2027-01-01
The interface, brand, icons and controls remain monochrome; chosen media and illustrative demo covers are exempt and must retain their natural color. Use distinct, licensed or original covers for each item, never grayscale the media itself. Controls use existing semantic Form V2 glyphs with accessible labels, not unlabeled decoration. Example series are explicit collections, not an implied external service.
