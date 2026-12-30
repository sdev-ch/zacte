# Zacte / Form — Design study 02 (historical study)

**Superseded historical comparison.** [Form 2.0](../../../DESIGN.md) is the approved design direction. The current [canonical icon library](../../icons/README.md) contains the corrected reciprocal Connect glyph, additional revised icons, and legacy references. This study's single-arrow Connect artwork and initial preview must not be used for implementation. No product release, brand geometry or palette is changed. The 39 glyphs below record the initial study only.

## Audit
V1 has consistent technical syntax but insufficient optical refinement: multiple redundant marks in channel zapping, rectangular remote silhouette, sharp frame corners, dense tiny marks, inconsistent negative space, mechanically equal stroke widths. At 16 px these can merge. The review is based on existing vector geometry, not measured user recognition. Avoid novelty at the expense of established media conventions.

## Historical design direction: Form
- Neutral, crisp silhouettes, intentional negative space, continuous curves, rounded frame corners (2–3 optical units), fewer internal marks.
- 24-unit viewport, nominal 1.7 stroke for standard 24–40px icons; small candidate uses 2.0 stroke at 16–20px. Filled play/stop and round-ended pause are purpose-specific. Small variants currently use the same underlying geometry; dense motifs still need individual small-size redesign and testing. Avoid arbitrary scaling for TV: use 32–40 logical glyph sizes and verify at couch distance.
- Preserve the canonical monochrome palette and functional green; color never carries state alone. No decorative green, shadows, glow or excessive cards.
- Zap up/down: a single directional chevron, with a visible 'Channel +'/'Channel −' (localized) label on the remote control. No embedded plus/minus or secondary marks. Channel +/- and volume +/- remain in clearly labeled separate groups. Bare chevrons are not standalone channel icons outside a labeled context.
- Remote: rounded elongated silhouette with one recognizable circular control and minimal lower details. Do not imitate commercial hardware.
- Multiview: rounded independent panes, not a table. Test small gaps before use. Connect separates pending, paired, sent and actual receiver-confirmed playback; do not equate detection with playback.
- General settings as a compact slider glyph is a candidate; check recognition against existing gear metaphor before adoption. Universal media controls retain familiar shapes.
- No proprietary graphic assets, no third-party brand references. Keep official Zacte and AIO vectors untouched.

## Components
TV: uncluttered media, visible focus, quick zap overlay, full D-pad navigation. Mobile: tactile controls, accessible channel and volume groups, generous 48dp targets, safe areas. Web/Desktop: whitespace, neutral toolbar, adaptive content, focus and hover. Icons are not containers: don't surround every glyph with a square tile. Use a single primary action and compact neutral secondary controls. Avoid thin text and over-rounded layout containers.

## Review gate
Compare V1/V2 at 16, 20, 24, 32, 40px in three themes; test real rendering at 1x/2x, stroke collisions, bounds, perceived weight, optical centering, directional meaning and accessible labels. Test recognition without prompting and task success in context. Test TV focus and couch legibility, keyboard and touch. Do not claim release-ready until those gates pass. The canonical library supersedes this historical study; follow its acceptance requirements and stable IDs.

[Comparison sheet](comparison.svg) · [Candidate sprite](icons.svg) · [Inventory](manifest.json) · [Interactive control sample (source)](preview.html)

References: [Icon usability](https://www.nngroup.com/articles/how-to-test-digital-icons/), [WCAG 2.2](https://www.w3.org/TR/WCAG22/), [Android TV focus](https://developer.android.com/design/ui/tv/guides/styles/focus-system).
