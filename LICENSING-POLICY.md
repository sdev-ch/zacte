# Zacte — authorship, licensing and sustainable development

Owner instructions: 1 January 2027. This policy records the public attribution decision and a licensing strategy for review. It is not an additional restriction on an existing license or a new license grant.

## Public authorship (confirmed)

**Copyright © 2026–2027 AIO — https://aio.sdev.ch/**

AIO is the public pseudonym/signature of the human author, who states that he is the sole human contributor to the original Zacte project. AIO is not represented here as a separate legal person. Use the existing AIO SVG mark for visual attribution, with readable text for copyright notices. Do not publish the author's civil name, private email or other private identifiers in repository files, public product pages, release assets, generated documentation or new commit metadata. Preserve the legal notices of third parties and the immutable historical record. Do not claim that existing Git history or public hosting metadata has been anonymized. Preserve proof of the link between the pseudonym and the author privately.

The author retains copyright to the extent that he holds legally protectable rights. AI-assisted development does not establish copyright in non-protectable material. Ownership of a domain is supporting evidence, not conclusive proof of ownership of every contribution. Third-party code, assets, media, standards and dependencies keep their own notices and rights.

## Historical grants and version boundary

The historical Apache-2.0 grants remain effective. The current development line is 0.1.5; the earlier owner instruction named 1.4.0 as the prospective GPL transition. Do not infer that this means 0.1.4 without confirmation. The release/0.1.5 branch already contains the GPLv3 text and a GPL-3.0-or-later policy for new original contributions, while various file headers and metadata still declare Apache-2.0. Report this accurately; no assertion that all prior releases are Apache-only. Do not silently replace existing grants, narrow an already granted GPL-or-later choice or rewrite tags/history.

## Recommended future licensing strategy — not yet adopted

Consider GNU AGPL version 3 (AGPL-3.0-only for newly licensed original material, subject to approval and dependency review), especially for new Zacte Connect network code and optional remote-access/VPN components. Section 13 requires operators of modified AGPL-covered programs that support remote network interaction to offer corresponding source to those remote users. It does not apply indiscriminately to independent services, every use of a VPN, or an entire business infrastructure. GPLv3 remains a valid option for distributed desktop/mobile/TV code; combined works must be assessed under their applicable compatibility provisions. Retain the earlier GPL decision until the owner approves an exact new scope/version. No new SPDX identifiers or license texts are imposed by this strategy document.

## Commercial arrangements

GPLv3 and AGPLv3 allow commercial use, redistribution for a fee and private modification, subject to their terms. Neither permits imposing a mandatory royalty for exercise of the granted rights. A requirement to pay merely for commercial use would not satisfy the Open Source Definition. Do not add such a restriction to a GNU license, or promise automatic revenue from compliant third-party use.

Subject to ownership and dependency clearance, the author may offer separate negotiated commercial licenses for original components to customers who need permissions beyond copyleft, including proprietary integration where legally possible. Such an alternative is optional; compliant open-source customers need not buy it. Existing Apache permissions remain available for historical code. Separate commercial terms cannot waive rights held by third parties, and no blanket proprietary licensing of the full product is promised. Paid integration, support, maintenance, official hardware and optional services may fund the work. No fixed prices or royalty rates are authorized yet.

## Attribution, branding and enforcement

Preserve existing copyright, license, attribution and modification notices as required. AIO must remain identified in the applicable notices, not necessarily on every downstream marketing screen. Do not claim ownership of independent implementations of ideas or open standards. Consider a separate brand/trademark policy, subject to existing rights and review; no claim of registered trademarks. No additional conditions restricting legitimate GNU-licensed rights.

## Before any new distribution or license change

- Confirm the exact version boundary and AGPL/GPL scope.
- Review original vs inherited vs third-party code and actual rights, including VPN dependencies and component boundaries.
- Align notices, SPDX, metadata, build instructions and corresponding source requirements; retain immutable earlier grants.
- Review package signatures and public commit metadata for privacy, without rewriting history or removing third-party credits.
- Keep source and technical details accessible on GitHub; consumer landing remains product-focused.
- Obtain qualified legal review before offering a commercial license or changing terms.

References: https://www.fedlex.admin.ch/eli/cc/1993/1798_1798_1798/en ; https://www.ige.ch/fr/proteger-votre-pi/droit-dauteur/proteger-une-oeuvre/prouver-la-paternite ; https://spdx.org/licenses/AGPL-3.0-only ; https://spdx.org/licenses/GPL-3.0-only ; https://opensource.org/osd ; https://www.qt.io/development/qt-framework/qt-licensing .

## GitHub hosting and commercial separation (reviewed 1 January 2027)

The applicable GitHub account agreement and product terms remain binding independently of Zacte's software license. Under the public GitHub Terms of Service, section D.3 preserves ownership of content; D.4 grants GitHub and affiliates rights to host, copy, analyze and improve services, including specified AI/ML training uses; D.5 permits viewing and forking public repositories through GitHub functionality. These grants are not paid and may survive removal for existing forks. D.7 retains moral rights subject to the service-related waiver stated there. Zacte's license does not cancel these contractual grants. Check the actual account agreement and applicable law before treating this summary as exhaustive.

A public fork or compliant commercial distribution is not itself infringement. For actual unauthorized copying, omitted required notices or noncompliant distribution, preserve dated evidence, identify the applicable release/file license, seek correction, and obtain legal advice before using GitHub's DMCA process. Do not file complaints against lawful forks. Keep private copies of original development history and release digests, enable account MFA, use a public AIO identity and GitHub's noreply commit address, verify actual commit and signing metadata, and keep credentials, identity proof and confidential commercial contracts outside public repositories. Existing history may still contain identifiers; no anonymity or retroactive removal is promised.

GitHub Pages remains a consumer-oriented open-source project site and preview distribution portal. No payment processing, commercial SaaS operation, or site primarily facilitating commercial transactions on Pages. If AIO later offers paid licensing, support, hardware or commercial remote-access services, host the commercial activity separately on infrastructure whose terms permit it. The future optional VPN/remote-access feature must not turn Pages into a commercial relay or backend. Use only authorized code/media and comply with API limits, third-party licenses, security and acceptable-use policies. No commercial service is activated by this document.

Official references:
- https://docs.github.com/en/site-policy/github-terms/github-terms-of-service (sections B, D, F, H)
- https://docs.github.com/en/site-policy/github-terms/github-terms-for-additional-products-and-features
- https://docs.github.com/en/pages/getting-started-with-github-pages/github-pages-limits
- https://docs.github.com/en/site-policy/content-removal-policies/dmca-takedown-policy
- https://docs.github.com/en/account-and-profile/how-tos/email-preferences/setting-your-commit-email-address
- https://spdx.org/licenses/AGPL-3.0-only.html
- https://opensource.org/osd
