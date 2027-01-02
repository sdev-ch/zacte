# Zacte maintainer instructions

For every visual, UX, frontend, media-control, icon, chart, documentation or marketing change, read [DESIGN.md](DESIGN.md) and [the canonical colors](design/tokens/colors.json) first. They are normative for Player, Browser, Remote, Connect, Signal and all platforms. They supersede older visual directions, including Mineral Jade. Keep black/white/gray dominant, functional green only where warranted, original Zacte/AIO geometry and a distinct original icon family. Respect each platform interaction model. Do not add parallel palettes, copy proprietary third-party assets, change version, remove features or alter security/media contracts. Run and record applicable acceptance checks; do not claim unexecuted tests. Owner approval is required for fundamental design changes. Also read docs/PROJECT.md and docs/QUALITY-GATES.md. If conflicts remain, report them before changing design fundamentals.

Before any icon work, read [Zacte Icons](design/icons/README.md), use the [canonical sprite](design/icons/zacte-icons.svg) and search [stable semantic IDs](design/icons/manifest.json). Do not generate replacements for existing symbols. New functions extend the shared library with matching catalog/manifest updates and visual acceptance evidence.

Form design revision 2.0 is authoritative. Use the 76 revised icons first; legacy V1 assets require individual review before new UI use. Connect must be reciprocal (two opposing arrows or curved chain), not a one-way transfer. Preserve existing IDs, palette and official logos. Do not publish internal sources of artistic inspiration. Validate optical size and real input contexts before shipping.

## Authorship and licensing
Use only the established public AIO signature and https://aio.sdev.ch/ for original project attribution. Never add the author's civil name or private contact identifiers to public files, releases or new commit metadata. Preserve third-party notices and historical grants. Read LICENSING-POLICY.md; no silent relicensing or new royalty conditions. AGPL and commercial licensing are proposals pending owner approval and rights review.


## Authorship and license — mandatory
Use AIO and aio@sdev.ch as public attribution/contact, never civil identity. New original code AGPL-3.0-only; preserve prior grants and third-party notices. Follow LICENSING-POLICY.md, COPYRIGHT.md and LICENSES/README.md; no executable distribution before license inventory and source/notice obligations are cleared. Keep GitHub Pages noncommercial project hosting.


## Core product first (owner decision 2027-01-01)
See [core scope and distribution decision](docs/CORE-PRODUCT-FIRST.md). Local Connect and base applications take precedence; VPN and commercial hardware are deferred, with the laboratory branch preserved. No weakening of AGPL, corresponding-source, graphical or distribution gates.

## Contribution policy
Official repository development is maintainer-led. No external code contributions or merges of external pull requests for the time being. Feedback and ordinary bugs via Issues without commitment; security reports follow SECURITY.md privately. Preserve all existing license rights. See CONTRIBUTING.md.
