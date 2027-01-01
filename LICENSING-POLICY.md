# Zacte — licensing and authorship policy

Owner instruction dated 1 January 2027. This is a prospective licensing policy, not a replacement for the actual license notices attached to previously distributed files or releases.

## Original authorship

The project owner states that he is the sole human contributor to the original Zacte project. Public project attribution currently uses AIO / sdev-ch. The legal copyright-holder designation should be confirmed by the owner before a formal named copyright notice is applied to every original source file. The author retains all copyright held by him; no copyright assignment to downstream users is implied. Third-party code, libraries, media and assets are excluded from this statement of original authorship and keep their actual notices and terms. AI-assisted development does not establish copyright in material that is not legally protectable.

## Prospective GNU GPL transition

The owner specified **version 1.4.0** as the prospective GNU GPL v3 transition for original Zacte code. The selected target license for that version is GPL-3.0-only (a fixed license version, not automatic adoption of future GPL revisions), subject to checking rights and the complete dependency/distribution inventory before publication. The owner must confirm the intended release number because the current development line is **0.1.5**, not 1.4.0.

Historical Apache-2.0 grants remain valid. Releases before 1.4.0 must be described according to the actual notices under which they were distributed; they cannot all be characterized as Apache-only: the existing release/0.1.5 branch already contains the GPLv3 text and a policy of GPL-3.0-or-later for new original contributions, while package metadata and many file headers still declare Apache-2.0. Do not revoke those earlier grants, retroactively alter tags, or silently change SPDX headers. Resolve the mixed-license inventory explicitly before the next licensing change.

## Attribution and downstream obligations

Preserve appropriate copyright notices, license notices and required attribution in covered copies. Mark modifications as required by the applicable license. GPLv3 permits commercial use, forks and private modification; distribution of GPL-covered works must satisfy the GPL, including corresponding source where required. Do not add restrictions that conflict with the license. Apache-2.0 components may be included in GPLv3-compatible combined works where applicable; their original notices remain. Trademark and brand rights are a distinct subject, and this policy makes no claim that Zacte is a registered trademark.

## Release checklist

- Confirm the exact version boundary and the owner's public copyright designation.
- Inventory all original, inherited and third-party source and media, including dependency license obligations.
- Align SPDX identifiers, package metadata, LICENSE, attribution and release notes with the actual distribution terms.
- Ensure corresponding source and build/install information are accessible alongside distributed binaries as required by the GPL. GitHub release assets can carry this information without cluttering the consumer landing page.
- Retain immutable historical license texts, tags and grants. No new license claim before the inventory passes.

References: https://www.gnu.org/licenses/gpl-3.0.html ; https://www.apache.org/licenses/LICENSE-2.0 ; https://apache.org/licenses/GPL-compatibility.html ; https://www.ige.ch/en/protecting-your-ip/copyright/protecting-a-work/assigning-copyright .
