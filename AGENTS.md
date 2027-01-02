# Zacte maintainer instructions

For every visual, UX, frontend, media-control, icon, chart, documentation or marketing change, read [DESIGN.md](DESIGN.md) and [the canonical colors](design/tokens/colors.json) first. They are normative for Player, Browser, Remote, Connect, Signal and all platforms. They supersede older visual directions, including Mineral Jade. Keep black/white/gray dominant, functional green only where warranted, original Zacte/AIO geometry and a distinct original icon family. Respect each platform interaction model. Do not add parallel palettes, copy proprietary third-party assets, change version, remove features or alter security/media contracts. Run and record applicable acceptance checks; do not claim unexecuted tests. Owner approval is required for fundamental design changes. Also read docs/PROJECT.md and docs/QUALITY-GATES.md. If conflicts remain, report them before changing design fundamentals.

Before any icon work, read [Zacte Icons](design/icons/README.md), use the [canonical sprite](design/icons/zacte-icons.svg) and search [stable semantic IDs](design/icons/manifest.json). Do not generate replacements for existing symbols. New functions extend the shared library with matching catalog/manifest updates and visual acceptance evidence.

Form design revision 2.0 is authoritative. Use the revised icons identified in the canonical manifest first; legacy V1 assets require individual review before new UI use. Connect must be reciprocal (two opposing arrows or curved chain), not a one-way transfer. Preserve existing IDs, palette and official logos. Do not publish internal sources of artistic inspiration. Validate optical size and real input contexts before shipping.

## Strict preservation and comparison
No silent loss of a command, setting, information, icon ID/variant, menu path, accessibility label or supported behavior during a visual change. Compare the previous and proposed state side by side (same viewport, content, language and input mode) wherever evidence is available; also compare all three themes. Keep the previous immutable reference and document intentional replacements, moved controls and equivalence. No new public parallel legacy UI is required. Do not remove a capability, weaken a test or close an acceptance gate without evidence and owner approval where removal is proposed. Preserve prior versions and source history; do not restore previously retired extensions or old branding as active features. See quality/ux-preservation-015.json. Source checks are not visual certification.

## Traceability and engineering evidence (0.1.5)
Read [the engineering ledger](docs/ENGINEERING-0.1.5.md) before work. Every owner-reported defect must have a stable requirement ID, observable acceptance, implementation location, evidence and status. A commit is not a passing test. Keep open gates visible; record regressions before adding scope. Update the ledger with new evidence, not optimistic percentages.

## Owner acceptance — no selective interpretation
Read [the owner acceptance register](docs/OWNER-ACCEPTANCE-0.1.5.md) before editing UI, presentation or sound. Preserve every recorded requirement; distinguish implemented, tested, visually reviewed, physically verified and owner accepted. Every new report becomes a traceable item, and unresolved details must be explicitly reported. Do not substitute aesthetic assertions or generic summaries for individual control inspection.


## Public identity and optional settings
Use Zacte with final E everywhere. GO ZACTE. is the international signature; French Zactez-le. is the cultural imperative. No retired branding in public labels, new filenames or marketing. Preserve immutable history and compatibility identifiers until tested migration. Optional filtering and sounds default off for new users; choices are reversible; never simulate a feature. Original or authorized test media only. See docs/PROJECT.md.

## Authorship and license — mandatory
Use AIO and aio@sdev.ch publicly, never the civil identity. New original code AGPL-3.0-only. Preserve historical grants and third-party terms. Read LICENSING-POLICY.md and LICENSES/README.md; do not publish new binaries without documented license clearance and corresponding-source/notice obligations.


## Core product first (owner decision 2027-01-01)
See [core scope and distribution decision](docs/CORE-PRODUCT-FIRST.md). Local Connect and base applications take precedence; VPN and commercial hardware are deferred, with the laboratory branch preserved. No weakening of AGPL, corresponding-source, graphical or distribution gates.

## Continuous protocol security (mandatory)
For every Connect change, read docs/SECURITY-DEVELOPMENT.md and update the threat/evidence ledger. Keep the automatic security gate mandatory for technical acceptance and publication; preserve ordinary compilation in parallel. No network endpoint or WAN activation until direct-path lab and independent threat review; do not claim a test is an independent security audit. No silent dependency, permission or fallback changes.

## Contribution policy
Official repository development is maintainer-led. No external code contributions or merges of external pull requests for the time being. Feedback and ordinary bugs via Issues without commitment; security reports follow SECURITY.md privately. Preserve all existing license rights. See CONTRIBUTING.md.
