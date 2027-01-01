# Zacte 0.1.5 — Device validation and evidence

## Public development preview, 1 January 2027

The project owner reports successful hands-on use on a physical phone and television. The exact hardware models, operating system versions, build identifiers and test recordings were not supplied with that report. These are owner-reported results, not independently reproduced laboratory tests. This does not mean that no physical-device tests have taken place.

The following independently traceable automated results refer to commit `437ed19f982d97eacdac2734501e07276b3715b7` and the [published preview](https://github.com/sdev-ch/zacte/releases/tag/v0.1.5-preview-437ed19f982d).

| Product | Environment | Result |
| --- | --- | --- |
| Zacte Browser Mobile | Android 15, API 35, x86_64 emulator | [2 tests passed](https://github.com/sdev-ch/zacte/actions/runs/53112197145/job/164469721754) |
| Zacte Browser Mobile | Android 16, API 36, x86_64 emulator | [2 tests passed](https://github.com/sdev-ch/zacte/actions/runs/53112197145/job/164469721702) |
| Zacte Browser TV | Android TV, API 36, 1080p emulator | [1 test passed](https://github.com/sdev-ch/zacte/actions/runs/53112197145/job/164469721637) |
| Zacte Player Mobile | Android 15, Pixel 6 emulator profile | [8 tests passed](https://github.com/sdev-ch/zacte/actions/runs/53112197145/job/164469425560) |
| Zacte Player TV | Android TV, API 36, 1080p emulator | [8 tests passed](https://github.com/sdev-ch/zacte/actions/runs/53112197145/job/164469425580) |
| Zacte Player Desktop | Windows Server 2025 build runner | [Build passed](https://github.com/sdev-ch/zacte/actions/runs/53112197145/job/164468420330) |
| Zacte Connect | Controlled Java sender and desktop receiver | [Authenticated handoff, explicit consent, actual decoded frames and playback receipts passed](https://github.com/sdev-ch/zacte/actions/runs/53112197145/job/164468420592) |
| Web Player and landing | Automated browser acceptance | [Web checks passed](https://github.com/sdev-ch/zacte/actions/runs/53112197094) |

[Full suite: 12/12 jobs successful](https://github.com/sdev-ch/zacte/actions/runs/53112197145). [Public publication and live checks successful](https://github.com/sdev-ch/zacte/actions/runs/53112230363).

## Scope

The published short Web recordings show actual selected media and favorites in the Web Player using original test media. They are not footage of the owner's physical phone and television. Full automatic cross-device library replication, Zacte Browser Desktop, additional hardware compatibility and final security review remain engineering work. No claim of universal compatibility or stable release certification is made.

The public landing presents the experience; these details remain accessible here for interested readers.
