# Development and release status

This page separates build verification, browser validation, website promotion and native distribution. It is a dated record, not a certification.

## Verified baseline — 2 January 2027

| Gate | Evidence | Result |
| --- | --- | --- |
| Web validation | [53272150615](https://github.com/sdev-ch/zacte/actions/runs/53272150615) | Passed |
| Website deployment | [53212585488](https://github.com/sdev-ch/zacte/actions/runs/53212585488) | Passed |
| Native build and tests | [53272150611](https://github.com/sdev-ch/zacte/actions/runs/53272150611) | All 12 technical jobs passed |
| Native distribution | [53272150611](https://github.com/sdev-ch/zacte/actions/runs/53272150611/job/164975080915) | Blocked: reviewed component-license and corresponding-source inventory pending |
| Legacy main workflow | [53209118366](https://github.com/sdev-ch/zacte/actions/runs/53209118366) | Historical Web acceptance failed in nova_browser.py; native jobs passed |

Tested runtime: [c8cfbfc4a0ed6b0f99b229be59a30fd40226fea5](https://github.com/sdev-ch/zacte/commit/c8cfbfc4a0ed6b0f99b229be59a30fd40226fea5). The legacy run relates to a different revision. The website and native installer revisions are deliberately independent. The previous published native preview remains available; it does not contain every current Web change. The live workflow badges on the repository home reflect their respective workflows, not a single blanket quality claim.

## Development references

- [Active branch](https://github.com/sdev-ch/zacte/tree/release/0.1.5)
- [Acceptance and roadmap](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/RELEASE-0.1.5.md)
- [Device validation](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/DEVICE-VALIDATION.md)
- [Owner acceptance and visual checks](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/OWNER-ACCEPTANCE-0.1.5.md)
- [All workflows](https://github.com/sdev-ch/zacte/actions)
- [Legacy workflow](https://github.com/sdev-ch/zacte/actions/workflows/build.yml)
- [License policy](../LICENSING-POLICY.md)

No new binary distribution clearance has been granted. No build or licensing gate is bypassed by this documentation change. See [core scope](CORE-PRODUCT-FIRST.md) for the deferred VPN/hardware work.

### Latest verified engineering baseline
The subsequent build at `e34b3cc2b8e70a5d663c824789070615c79fa87d` passed all twelve technical jobs ([53273333724](https://github.com/sdev-ch/zacte/actions/runs/53273333724)); Android, Browser and npm license evidence collection also passed ([53273333699](https://github.com/sdev-ch/zacte/actions/runs/53273333699)). Windows runtime notices are complete in artifact 18455223649. This does not itself grant distribution clearance. Native publication was skipped, not a failed compiler. The new isolated Windows build `293818a23e43381af4c52984e3af5f87f706267d` addresses an accidental parent npm link and is undergoing validation. Web promotion is independently pinned to the already validated `c8cfbfc` runtime. Previously published installers are unchanged.

## Current promoted runtime candidate — 2027-01-02
Exact revision `f9f3c5a94b6a22f7170c968a73e4c596cf33e07d`: [Web validation](https://github.com/sdev-ch/zacte/actions/runs/53294987433) and [all twelve technical native jobs](https://github.com/sdev-ch/zacte/actions/runs/53294987454) passed. Multi-screen offline delivery, independent receipts and single invitation setup tested in Chromium/Firefox browser profiles. Windows isolated EXE build passed. Physical-device acceptance and automatic signaling are not established. Public promotion pinned to this tested Web revision; native installer links stay on the previous published release pending distribution review. Historical evidence above is retained, not rewritten.

### Podcast Web promotion — 2027-01-02
Revision `8ee8ac189c578b5d003963ff567608765f74f459`: Web validation and suite Web gates succeeded ([53296816331](https://github.com/sdev-ch/zacte/actions/runs/53296816331), [53296816333](https://github.com/sdev-ch/zacte/actions/runs/53296816333)). Windows and Android packages compiled; 11 of 12 technical jobs passed. Browser Android 35 failed during instrumented touch injection (window ownership error). This is not treated as a successful native acceptance. The independent Web promotion preserves both passing Web gates and unchanged native installer links. Podcast support is limited to the compatible Web/Desktop adapter; physical cross-device playback remains unverified.

### Continuity storytelling
The consumer overlay includes a monochrome three-device SVG showing a shared playback position at 18:42, with a scroll-driven transfer trace and final confirmation. Reduced-motion shows the completed state. Localized existing continuity text, no claim of automatic signalling. Added motion/geometry regression on mobile and desktop. Current public runtime stays pinned to the tested podcast revision until the next suite passes.

### 2027-01-02 — validated recovery baseline and mandatory security promotion
Runtime d43a2c175cdb893a72338c3bae84ffc4ebc102d4: [Web](https://github.com/sdev-ch/zacte/actions/runs/53308634050) and [twelve native/technical jobs](https://github.com/sdev-ch/zacte/actions/runs/53308634020) passed. Native publication skipped pending license clearance. Site promotion pinned to this exact baseline (precedes reusable security job; exception applies to this SHA only); all subsequent promotions require successful reusable security jobs in both workflows in addition to existing independent Web gates. Native installers remain the previously published revision. Local screen names, offline committed resume, and encrypted library/preferences recovery now represented in twelve locales. No WAN functionality marketed. New lab revision 12d2432729f417b442ad8e28ad437dd80468ab39 passed Chromium and Firefox actual host-path data-channel security tests in [53311344714](https://github.com/sdev-ch/zacte/actions/runs/53311344714) and [53311344740](https://github.com/sdev-ch/zacte/actions/runs/53311344740); complete suite and independently routed WAN acceptance remain separate.

### 2027-01-02 — security-gated promotion
Runtime 5bb06ffcbf9db2dd57df88209110f89ce198e79c: [native and security](https://github.com/sdev-ch/zacte/actions/runs/53323047246) (14 successful jobs, publication skipped), [Web and security](https://github.com/sdev-ch/zacte/actions/runs/53323047575) (both successful). Encrypted signaling passes Chromium and Firefox, with 21 unit tests in each security job. Site status updated in twelve locales; WAN remains lab-only. The historical security-gate exception has been removed, and future Web promotion requires both security jobs. Installer links remain pinned to the previous published artifacts. No new distribution approval.

### Latest validated revision and repository governance
Runtime 63b56de661c8316a47d518690ec0ebe1a48ead47: native 14/14 jobs passed, native publication skipped; Web and security both passed ([native](https://github.com/sdev-ch/zacte/actions/runs/53325217310), [Web](https://github.com/sdev-ch/zacte/actions/runs/53325217332)). Staged-only private delivery remains laboratory-only. Promote this exact Web revision with unchanged previously published installer links. The official repository temporarily accepts no external code contributions; feedback and ordinary bugs remain welcome, security reports private. No change to license grants. Correct public copy in the promotion overlay, including localized AIO text.

### 2027-01-02 — private library replica baseline
Exact runtime 202c6448cb0512ef42a5645d23266f5a09b5fcfa: [native and security](https://github.com/sdev-ch/zacte/actions/runs/53328939618) (14 successful jobs; native publication skipped), [Web and security](https://github.com/sdev-ch/zacte/actions/runs/53328939509) passed. Security unit suite: 25 passed, zero failures. Signed library register converges in isolated three-replica tests; not a user-facing feature. Latest encrypted persistence candidate 9cbfd65eecfd51a37fc6791c907a791eac4ebadb is pending CI, with fixed pinned membership and cross-database revocation race explicitly documented. Promote only the validated runtime; previously published native installer links unchanged.
