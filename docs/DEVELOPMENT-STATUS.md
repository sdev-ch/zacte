# Development and release status

This page separates build verification, browser validation, website promotion and native distribution. It is a dated record, not a certification.

## Verified baseline — 2 January 2027

| Gate | Evidence | Result |
| --- | --- | --- |
| Web validation | [53212502430](https://github.com/sdev-ch/zacte/actions/runs/53212502430) | Passed |
| Website deployment | [53212585488](https://github.com/sdev-ch/zacte/actions/runs/53212585488) | Passed |
| Native build and tests | [53212502490](https://github.com/sdev-ch/zacte/actions/runs/53212502490) | All 12 technical jobs passed |
| Native distribution | [53212502490](https://github.com/sdev-ch/zacte/actions/runs/53212502490/job/164788233025) | Blocked: reviewed component-license and corresponding-source inventory pending |
| Legacy main workflow | [53209118366](https://github.com/sdev-ch/zacte/actions/runs/53209118366) | Historical Web acceptance failed in nova_browser.py; native jobs passed |

Tested runtime: [061b240cb1bb4949a34f1523731aeaedfaa94d81](https://github.com/sdev-ch/zacte/commit/061b240cb1bb4949a34f1523731aeaedfaa94d81). The legacy run relates to a different revision. The website and native installer revisions are deliberately independent. The previous published native preview remains available; it does not contain every current Web change. The live workflow badges on the repository home reflect their respective workflows, not a single blanket quality claim.

## Development references

- [Active branch](https://github.com/sdev-ch/zacte/tree/release/0.1.5)
- [Acceptance and roadmap](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/RELEASE-0.1.5.md)
- [Device validation](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/DEVICE-VALIDATION.md)
- [Owner acceptance and visual checks](https://github.com/sdev-ch/zacte/blob/release/0.1.5/docs/OWNER-ACCEPTANCE-0.1.5.md)
- [All workflows](https://github.com/sdev-ch/zacte/actions)
- [Legacy workflow](https://github.com/sdev-ch/zacte/actions/workflows/build.yml)
- [License policy](../LICENSING-POLICY.md)

No new binary distribution clearance has been granted. No build or licensing gate is bypassed by this documentation change. See [core scope](CORE-PRODUCT-FIRST.md) for the deferred VPN/hardware work.
